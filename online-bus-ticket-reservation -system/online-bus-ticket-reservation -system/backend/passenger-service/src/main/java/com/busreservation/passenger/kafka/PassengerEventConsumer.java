// ==========================================================================
// PASSENGER KAFKA EVENT CONSUMER
// Listens to passenger-events topic and syncs new passenger profiles
// ==========================================================================
package com.busreservation.passenger.kafka;

import com.busreservation.passenger.service.PassengerService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class PassengerEventConsumer {

    private static final Logger LOG = LoggerFactory.getLogger(PassengerEventConsumer.class);
    private final PassengerService passengerService;
    private final ObjectMapper objectMapper;

    public PassengerEventConsumer(PassengerService passengerService, ObjectMapper objectMapper) {
        this.passengerService = passengerService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "passenger-events", groupId = "passenger-service-group")
    public void onPassengerEvent(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String eventType = node.path("eventType").asText();
            if ("USER_REGISTERED".equals(eventType)) {
                Long userId = node.hasNonNull("userId") ? node.get("userId").asLong() : null;
                String fullName = node.path("fullName").asText("Passenger");
                String email = node.path("email").asText("");
                String phone = node.path("phone").asText("0000000000");
                if (!email.isBlank()) {
                    passengerService.upsertFromRegistrationEvent(userId, fullName, email, phone);
                    LOG.info("[PASSENGER-KAFKA] Synced passenger profile for {}", email);
                }
            }
        } catch (Exception ex) {
            LOG.error("[PASSENGER-KAFKA] Failed to process passenger event: {}", ex.getMessage());
        }
    }
}
