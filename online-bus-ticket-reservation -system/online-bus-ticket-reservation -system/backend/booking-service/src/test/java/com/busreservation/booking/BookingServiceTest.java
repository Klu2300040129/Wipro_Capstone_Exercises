// ==========================================================================
// BOOKING SERVICE UNIT TESTS (JUnit 5 + Mockito)
// Tests booking creation, double-booking guard, cancellation & refund policy
// ==========================================================================
package com.busreservation.booking;

import com.busreservation.booking.client.NotificationServiceClient;
import com.busreservation.booking.client.PaymentServiceClient;
import com.busreservation.booking.client.RouteServiceClient;
import com.busreservation.booking.dto.BookingRequest;
import com.busreservation.booking.kafka.BookingEventProducer;
import com.busreservation.booking.model.Booking;
import com.busreservation.booking.repository.BookingRepository;
import com.busreservation.booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RouteServiceClient routeClient;

    @Mock
    private PaymentServiceClient paymentClient;

    @Mock
    private NotificationServiceClient notificationClient;

    @Mock
    private BookingEventProducer eventProducer;

    @InjectMocks
    private BookingService bookingService;

    @Test
    void createBookingConfirmsSeatsAndProcessesPayment() {
        BookingRequest req = buildSampleRequest("L01");

        when(bookingRepository.findBookedSeatNumbersByScheduleId(1L)).thenReturn(List.of("L02"));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            if (b.getId() == null) b.setId(99L);
            return b;
        });
        when(paymentClient.processPayment(any())).thenReturn(Map.of(
                "status", 201,
                "data", Map.of("transactionRef", "TXN-TEST123")
        ));

        Booking result = bookingService.createBooking(req);

        assertNotNull(result.getPnrNumber());
        assertEquals("CONFIRMED", result.getBookingStatus());
        assertEquals("PAID", result.getPaymentStatus());
        assertEquals("TXN-TEST123", result.getPaymentReference());
        assertEquals(new BigDecimal("1150"), result.getTotalAmount());
        verify(routeClient, times(1)).reserveSeats(1L, 1);
        verify(eventProducer, times(1)).publishBookingEvent(eq("BOOKING_CONFIRMED"), any(Booking.class));
    }

    @Test
    void createBookingRejectsAlreadyBookedSeat() {
        BookingRequest req = buildSampleRequest("L02");
        when(bookingRepository.findBookedSeatNumbersByScheduleId(1L)).thenReturn(List.of("L02"));

        assertThrows(IllegalStateException.class, () -> bookingService.createBooking(req));
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void calculateRefundFollowsPolicyTiers() {
        BigDecimal fare = new BigDecimal("1000.00");
        assertEquals(new BigDecimal("900.00"),
                bookingService.calculateRefundAmount(fare, LocalDate.now().plusDays(5)));
        assertEquals(new BigDecimal("750.00"),
                bookingService.calculateRefundAmount(fare, LocalDate.now().plusDays(1)));
        assertEquals(new BigDecimal("500.00"),
                bookingService.calculateRefundAmount(fare, LocalDate.now()));
    }

    @Test
    void cancelBookingReleasesSeatsAndTriggersRefund() {
        Booking existing = new Booking();
        existing.setId(10L);
        existing.setPnrNumber("PNRTEST123");
        existing.setScheduleId(1L);
        existing.setPassengerEmail("ravi@example.com");
        existing.setSourceCity("Vijayawada");
        existing.setDestinationCity("Hyderabad");
        existing.setTravelDate(LocalDate.now().plusDays(4));
        existing.setTotalAmount(new BigDecimal("1000.00"));
        existing.setBookingStatus("CONFIRMED");

        when(bookingRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> inv.getArgument(0));

        Booking cancelled = bookingService.cancelBooking(10L, "Change of plans");

        assertEquals("CANCELLED", cancelled.getBookingStatus());
        assertEquals(new BigDecimal("900.00"), cancelled.getRefundAmount());
        verify(paymentClient, times(1)).processRefund(any());
        verify(eventProducer, times(1)).publishBookingEvent(eq("BOOKING_CANCELLED"), any(Booking.class));
    }

    private BookingRequest buildSampleRequest(String seatNumber) {
        BookingRequest req = new BookingRequest();
        req.setPassengerName("Ravi Kumar");
        req.setPassengerEmail("ravi@example.com");
        req.setPassengerPhone("9876543212");
        req.setScheduleId(1L);
        req.setBusId(1L);
        req.setBusName("Orange Volvo 9600");
        req.setSourceCity("Vijayawada");
        req.setDestinationCity("Hyderabad");
        req.setTravelDate(LocalDate.now().plusDays(2));
        req.setPaymentMethod("UPI");

        BookingRequest.SeatSelection seat = new BookingRequest.SeatSelection();
        seat.setSeatNumber(seatNumber);
        seat.setPassengerName("Ravi Kumar");
        seat.setPassengerAge(28);
        seat.setPassengerGender("MALE");
        seat.setSeatFare(new BigDecimal("1150"));
        req.setSeats(List.of(seat));
        return req;
    }
}
