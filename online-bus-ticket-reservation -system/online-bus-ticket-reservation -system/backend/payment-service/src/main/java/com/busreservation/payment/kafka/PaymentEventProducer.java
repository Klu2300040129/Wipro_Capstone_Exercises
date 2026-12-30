// ==========================================================================
// PAYMENT KAFKA PRODUCER
// Publishes payment success and refund events to payment-events topic
// ==========================================================================
package com.busreservation.payment.kafka;

import com.busreservation.payment.model.Payment;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class PaymentEventProducer {

    public static final String PAYMENT_EVENTS_TOPIC = "payment-events";
    private static final Logger LOG = LoggerFactory.getLogger(PaymentEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishPaymentEvent(String eventType, Payment payment) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("eventType", eventType);
            payload.put("transactionRef", payment.getTransactionRef());
            payload.put("pnrNumber", payment.getPnrNumber());
            payload.put("passengerEmail", payment.getPassengerEmail());
            payload.put("amount", payment.getAmount());
            payload.put("refundAmount", payment.getRefundAmount());
            payload.put("paymentMethod", payment.getPaymentMethod());
            payload.put("status", payment.getStatus());
            payload.put("timestamp", LocalDateTime.now().toString());

            String json = objectMapper.writeValueAsString(payload);
            kafkaTemplate.send(PAYMENT_EVENTS_TOPIC, payment.getPnrNumber(), json)
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            LOG.warn("[PAYMENT-KAFKA] Broker offline for {} ({}): {}",
                                    eventType, payment.getPnrNumber(), ex.getMessage());
                        } else {
                            LOG.info("[PAYMENT-KAFKA] Published {} for {}", eventType, payment.getPnrNumber());
                        }
                    });
        } catch (Exception ex) {
            LOG.warn("[PAYMENT-KAFKA] Failed to emit event: {}", ex.getMessage());
        }
    }
}
