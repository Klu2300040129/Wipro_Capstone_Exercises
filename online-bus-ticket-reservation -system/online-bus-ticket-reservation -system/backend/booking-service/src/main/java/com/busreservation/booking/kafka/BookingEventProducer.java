// ==========================================================================
// BOOKING KAFKA EVENT PRODUCER
// ==========================================================================
package com.busreservation.booking.kafka;

import com.busreservation.booking.model.Booking;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class BookingEventProducer {

    public static final String BOOKING_EVENTS_TOPIC = "booking-events";
    private static final Logger LOG = LoggerFactory.getLogger(BookingEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public BookingEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishBookingEvent(String eventType, Booking booking) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventType", eventType);
            payload.put("pnrNumber", booking.getPnrNumber());
            payload.put("passengerEmail", booking.getPassengerEmail());
            payload.put("passengerName", booking.getPassengerName());
            payload.put("sourceCity", booking.getSourceCity());
            payload.put("destinationCity", booking.getDestinationCity());
            payload.put("travelDate", String.valueOf(booking.getTravelDate()));
            payload.put("totalAmount", booking.getTotalAmount());
            payload.put("refundAmount", booking.getRefundAmount());
            payload.put("status", booking.getBookingStatus());
            payload.put("timestamp", LocalDateTime.now().toString());

            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(BOOKING_EVENTS_TOPIC, booking.getPnrNumber(), json)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            LOG.warn("[BOOKING-KAFKA] Broker offline for {} ({}): {}",
                                    eventType, booking.getPnrNumber(), ex.getMessage());
                        } else {
                            LOG.info("[BOOKING-KAFKA] Published {} for {}", eventType, booking.getPnrNumber());
                        }
                    });
        } catch (Exception ex) {
            LOG.warn("[BOOKING-KAFKA] Could not publish event: {}", ex.getMessage());
        }
    }
}
