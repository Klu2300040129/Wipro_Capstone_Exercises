// ==========================================================================
// AUTH KAFKA EVENT PRODUCER
// Publishes passenger registration events to the passenger-events topic
// ==========================================================================
package com.busreservation.auth.kafka;

import com.busreservation.auth.model.User;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthEventProducer {

    public static final String PASSENGER_EVENTS_TOPIC = "passenger-events";
    private static final Logger LOG = LoggerFactory.getLogger(AuthEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public AuthEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    // Publish user registration event without failing registration if broker is offline
    public void publishUserRegistered(User user) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventType", "USER_REGISTERED");
            payload.put("userId", user.getId());
            payload.put("fullName", user.getFullName());
            payload.put("email", user.getEmail());
            payload.put("phone", user.getPhone());
            payload.put("role", user.getRole().name());
            payload.put("timestamp", LocalDateTime.now().toString());

            String message = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(PASSENGER_EVENTS_TOPIC, user.getEmail(), message)
                    .whenComplete((result, ex) -> {
                        if (ex != null) {
                            LOG.warn("[AUTH-KAFKA] Broker unavailable for USER_REGISTERED ({}): {}",
                                    user.getEmail(), ex.getMessage());
                        } else {
                            LOG.info("[AUTH-KAFKA] Published USER_REGISTERED for {}", user.getEmail());
                        }
                    });
        } catch (Exception ex) {
            LOG.warn("[AUTH-KAFKA] Could not emit registration event: {}", ex.getMessage());
        }
    }
}
