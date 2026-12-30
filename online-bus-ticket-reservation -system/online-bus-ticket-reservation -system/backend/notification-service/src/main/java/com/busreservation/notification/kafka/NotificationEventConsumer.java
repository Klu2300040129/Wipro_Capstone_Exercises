// ==========================================================================
// NOTIFICATION KAFKA CONSUMER
// Consumes passenger-events, booking-events, and payment-events topics
// ==========================================================================
package com.busreservation.notification.kafka;

import com.busreservation.notification.model.Notification;
import com.busreservation.notification.repository.NotificationRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class NotificationEventConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationRepository repository;
    private final ObjectMapper objectMapper;

    public NotificationEventConsumer(NotificationRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "passenger-events", groupId = "notification-service-group")
    public void consumePassengerEvents(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String email = node.path("email").asText("unknown@busreserve.com");
            String name = node.path("fullName").asText("Passenger");
            saveNotification(email, "USER_REGISTERED", "passenger-events",
                    "Welcome to BusReserve!",
                    "Hi " + name + ", your account is ready. Search buses and book tickets effortlessly.",
                    String.valueOf(node.path("userId").asText("")));
        } catch (Exception ex) {
            LOG.error("[NOTIF-KAFKA] Error processing passenger event: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = "booking-events", groupId = "notification-service-group")
    public void consumeBookingEvents(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String eventType = node.path("eventType").asText("BOOKING_EVENT");
            String pnr = node.path("pnrNumber").asText("");
            String email = node.path("passengerEmail").asText("unknown@busreserve.com");
            String route = node.path("sourceCity").asText("") + " -> " + node.path("destinationCity").asText("");
            String travelDate = node.path("travelDate").asText("");

            String subject = "BOOKING_CANCELLED".equals(eventType)
                    ? "Ticket Cancelled - PNR " + pnr
                    : "Booking Confirmed - PNR " + pnr;
            String body = "BOOKING_CANCELLED".equals(eventType)
                    ? "Your booking " + pnr + " for " + route + " on " + travelDate + " has been cancelled."
                    : "Your e-ticket " + pnr + " for " + route + " on " + travelDate + " is confirmed!";

            saveNotification(email, eventType, "booking-events", subject, body, pnr);
        } catch (Exception ex) {
            LOG.error("[NOTIF-KAFKA] Error processing booking event: {}", ex.getMessage());
        }
    }

    @KafkaListener(topics = "payment-events", groupId = "notification-service-group")
    public void consumePaymentEvents(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String eventType = node.path("eventType").asText("PAYMENT_EVENT");
            String pnr = node.path("pnrNumber").asText("");
            String email = node.path("passengerEmail").asText("unknown@busreserve.com");
            String txnRef = node.path("transactionRef").asText("");
            String amount = "PAYMENT_REFUNDED".equals(eventType)
                    ? node.path("refundAmount").asText("0")
                    : node.path("amount").asText("0");

            String subject = "PAYMENT_REFUNDED".equals(eventType)
                    ? "Refund Processed - PNR " + pnr
                    : "Payment Receipt - " + txnRef;
            String body = "PAYMENT_REFUNDED".equals(eventType)
                    ? "Refund of Rs." + amount + " has been initiated for PNR " + pnr + "."
                    : "Payment of Rs." + amount + " received (Ref: " + txnRef + ") for PNR " + pnr + ".";

            saveNotification(email, eventType, "payment-events", subject, body, txnRef);
        } catch (Exception ex) {
            LOG.error("[NOTIF-KAFKA] Error processing payment event: {}", ex.getMessage());
        }
    }

    private void saveNotification(
            String email, String eventType, String topic, String subject, String body, String refId
    ) {
        Notification notification = new Notification();
        notification.setRecipientEmail(email);
        notification.setEventType(eventType);
        notification.setTopic(topic);
        notification.setSubject(subject);
        notification.setMessage(body);
        notification.setReferenceId(refId);
        notification.setStatus("DELIVERED");
        repository.save(notification);
        LOG.info("[NOTIF] Stored {} notification for {}", eventType, email);
    }
}
