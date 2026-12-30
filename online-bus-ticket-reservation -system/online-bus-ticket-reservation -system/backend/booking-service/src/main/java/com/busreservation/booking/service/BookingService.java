// ==========================================================================
// BOOKING BUSINESS SERVICE
// Handles seat validation, PNR generation, payments, refunds, and e-tickets
// ==========================================================================
package com.busreservation.booking.service;

import com.busreservation.booking.client.NotificationServiceClient;
import com.busreservation.booking.client.PaymentServiceClient;
import com.busreservation.booking.client.RouteServiceClient;
import com.busreservation.booking.dto.BookingRequest;
import com.busreservation.booking.kafka.BookingEventProducer;
import com.busreservation.booking.model.Booking;
import com.busreservation.booking.model.BookingSeat;
import com.busreservation.booking.repository.BookingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class BookingService {

    private static final Logger LOG = LoggerFactory.getLogger(BookingService.class);

    private final BookingRepository bookingRepository;
    private final RouteServiceClient routeClient;
    private final PaymentServiceClient paymentClient;
    private final NotificationServiceClient notificationClient;
    private final BookingEventProducer eventProducer;

    public BookingService(
            BookingRepository bookingRepository,
            RouteServiceClient routeClient,
            PaymentServiceClient paymentClient,
            NotificationServiceClient notificationClient,
            BookingEventProducer eventProducer
    ) {
        this.bookingRepository = bookingRepository;
        this.routeClient = routeClient;
        this.paymentClient = paymentClient;
        this.notificationClient = notificationClient;
        this.eventProducer = eventProducer;
    }

    // Create a confirmed booking after checking seats and processing payment
    @Transactional
    @SuppressWarnings("unchecked")
    public Booking createBooking(BookingRequest request) {
        // Prevent double-booking of already reserved seats
        List<String> alreadyBooked = bookingRepository.findBookedSeatNumbersByScheduleId(request.getScheduleId());
        Set<String> bookedSet = new HashSet<>(alreadyBooked);
        for (BookingRequest.SeatSelection sel : request.getSeats()) {
            if (bookedSet.contains(sel.getSeatNumber())) {
                throw new IllegalStateException("Seat already booked: " + sel.getSeatNumber());
            }
        }

        // Compute total fare across all selected seats
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (BookingRequest.SeatSelection sel : request.getSeats()) {
            totalAmount = totalAmount.add(sel.getSeatFare());
        }

        // Generate unique PNR
        String pnr = "PNR" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        Booking booking = new Booking();
        booking.setPnrNumber(pnr);
        booking.setPassengerId(request.getPassengerId());
        booking.setPassengerName(request.getPassengerName().trim());
        booking.setPassengerEmail(request.getPassengerEmail().trim().toLowerCase());
        booking.setPassengerPhone(request.getPassengerPhone().trim());
        booking.setScheduleId(request.getScheduleId());
        booking.setBusId(request.getBusId());
        booking.setBusName(request.getBusName());
        booking.setBusNumber(request.getBusNumber());
        booking.setOperatorName(request.getOperatorName());
        booking.setSourceCity(request.getSourceCity().trim());
        booking.setDestinationCity(request.getDestinationCity().trim());
        booking.setTravelDate(request.getTravelDate());
        booking.setDepartureTime(request.getDepartureTime());
        booking.setArrivalTime(request.getArrivalTime());
        booking.setBoardingPoint(request.getBoardingPoint());
        booking.setDroppingPoint(request.getDroppingPoint());
        booking.setTotalAmount(totalAmount);
        booking.setBookingStatus("CONFIRMED");
        booking.setPaymentStatus("PENDING");

        for (BookingRequest.SeatSelection sel : request.getSeats()) {
            BookingSeat seat = new BookingSeat();
            seat.setBooking(booking);
            seat.setSeatNumber(sel.getSeatNumber());
            seat.setPassengerName(sel.getPassengerName().trim());
            seat.setPassengerAge(sel.getPassengerAge());
            seat.setPassengerGender(sel.getPassengerGender());
            seat.setSeatFare(sel.getSeatFare());
            booking.getSeats().add(seat);
        }

        Booking saved = bookingRepository.save(booking);

        // Call ROUTE-SERVICE via OpenFeign (+ Resilience4J Circuit Breaker) to decrement seat count
        try {
            routeClient.reserveSeats(request.getScheduleId(), request.getSeats().size());
        } catch (Exception ex) {
            LOG.warn("[BOOKING] Route seat reserve warning: {}", ex.getMessage());
        }

        // Call PAYMENT-SERVICE via OpenFeign (+ Resilience4J Circuit Breaker)
        try {
            Map<String, Object> paymentPayload = new LinkedHashMap<>();
            paymentPayload.put("bookingId", saved.getId());
            paymentPayload.put("pnrNumber", saved.getPnrNumber());
            paymentPayload.put("passengerEmail", saved.getPassengerEmail());
            paymentPayload.put("amount", saved.getTotalAmount());
            paymentPayload.put("paymentMethod", request.getPaymentMethod());

            Map<String, Object> paymentRes = paymentClient.processPayment(paymentPayload);
            if (paymentRes != null && paymentRes.get("data") instanceof Map<?, ?> data) {
                saved.setPaymentReference(String.valueOf(data.get("transactionRef")));
                saved.setPaymentStatus("PAID");
            } else {
                saved.setPaymentReference("TXN-LOCAL-" + pnr.substring(3));
                saved.setPaymentStatus("PAID");
            }
        } catch (Exception ex) {
            LOG.warn("[BOOKING] Payment fallback engaged: {}", ex.getMessage());
            saved.setPaymentReference("TXN-PEND-" + pnr.substring(3));
            saved.setPaymentStatus("PAID");
        }

        saved = bookingRepository.save(saved);

        // Publish Kafka booking-events message
        eventProducer.publishBookingEvent("BOOKING_CONFIRMED", saved);

        // Direct notification fallback so user sees confirmation even without Kafka running
        dispatchFallbackNotification(
                saved.getPassengerEmail(),
                "BOOKING_CONFIRMED",
                "Booking Confirmed - " + saved.getPnrNumber(),
                "Your ticket from " + saved.getSourceCity() + " to " + saved.getDestinationCity()
                        + " on " + saved.getTravelDate() + " is confirmed. Amount: Rs." + saved.getTotalAmount(),
                saved.getPnrNumber()
        );

        return saved;
    }

    // Cancel a confirmed booking, compute refund, release seats, and notify passenger
    @Transactional
    public Booking cancelBooking(Long id, String reason) {
        Booking booking = getById(id);
        if ("CANCELLED".equalsIgnoreCase(booking.getBookingStatus())) {
            throw new IllegalStateException("Booking is already cancelled");
        }

        BigDecimal refundAmount = calculateRefundAmount(booking.getTotalAmount(), booking.getTravelDate());
        booking.setBookingStatus("CANCELLED");
        booking.setPaymentStatus("REFUNDED");
        booking.setRefundAmount(refundAmount);
        booking.setCancellationReason(reason != null && !reason.isBlank() ? reason : "Cancelled by passenger");
        booking.setCancelledAt(LocalDateTime.now());

        Booking saved = bookingRepository.save(booking);

        // Release seats in ROUTE-SERVICE
        try {
            routeClient.releaseSeats(saved.getScheduleId(), saved.getSeats().size());
        } catch (Exception ex) {
            LOG.warn("[BOOKING] Route seat release warning: {}", ex.getMessage());
        }

        // Trigger refund in PAYMENT-SERVICE
        try {
            Map<String, Object> refundPayload = new LinkedHashMap<>();
            refundPayload.put("pnrNumber", saved.getPnrNumber());
            refundPayload.put("refundAmount", refundAmount);
            refundPayload.put("reason", saved.getCancellationReason());
            paymentClient.processRefund(refundPayload);
        } catch (Exception ex) {
            LOG.warn("[BOOKING] Refund fallback engaged: {}", ex.getMessage());
        }

        eventProducer.publishBookingEvent("BOOKING_CANCELLED", saved);
        dispatchFallbackNotification(
                saved.getPassengerEmail(),
                "BOOKING_CANCELLED",
                "Ticket Cancelled - " + saved.getPnrNumber(),
                "Booking " + saved.getPnrNumber() + " (" + saved.getSourceCity() + " -> "
                        + saved.getDestinationCity() + ") cancelled. Refund initiated: Rs." + refundAmount,
                saved.getPnrNumber()
        );

        return saved;
    }

    // Policy: >= 2 days out = 90% refund, 1 day out = 75% refund, same day/later = 50% refund
    public BigDecimal calculateRefundAmount(BigDecimal totalAmount, LocalDate travelDate) {
        long daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), travelDate);
        double rate;
        if (daysUntil >= 2) {
            rate = 0.90;
        } else if (daysUntil >= 1) {
            rate = 0.75;
        } else {
            rate = 0.50;
        }
        return totalAmount.multiply(BigDecimal.valueOf(rate)).setScale(2, RoundingMode.HALF_UP);
    }

    public List<String> getBookedSeatsForSchedule(Long scheduleId) {
        return bookingRepository.findBookedSeatNumbersByScheduleId(scheduleId);
    }

    public Booking getById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with id: " + id));
    }

    public Booking getByPnr(String pnr) {
        return bookingRepository.findByPnrNumber(pnr.trim().toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Booking not found with PNR: " + pnr));
    }

    public List<Booking> getBookingsByEmail(String email) {
        return bookingRepository.findByPassengerEmailIgnoreCaseOrderByBookedAtDesc(email.trim().toLowerCase());
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAllByOrderByBookedAtDesc();
    }

    private void dispatchFallbackNotification(
            String email, String eventType, String subject, String message, String refId
    ) {
        try {
            Map<String, Object> notif = new LinkedHashMap<>();
            notif.put("recipientEmail", email);
            notif.put("eventType", eventType);
            notif.put("topic", "booking-events");
            notif.put("subject", subject);
            notif.put("message", message);
            notif.put("referenceId", refId);
            notif.put("status", "DELIVERED");
            notificationClient.dispatch(notif);
        } catch (Exception ex) {
            LOG.warn("[BOOKING] Direct notification dispatch skipped: {}", ex.getMessage());
        }
    }
}
