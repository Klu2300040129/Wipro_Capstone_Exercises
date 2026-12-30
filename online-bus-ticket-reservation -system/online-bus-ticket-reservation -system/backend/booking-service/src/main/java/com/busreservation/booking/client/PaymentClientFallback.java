// ==========================================================================
// PAYMENT SERVICE CIRCUIT BREAKER FALLBACK
// ==========================================================================
package com.busreservation.booking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class PaymentClientFallback implements PaymentServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(PaymentClientFallback.class);

    @Override
    public Map<String, Object> processPayment(Map<String, Object> request) {
        LOG.warn("[BOOKING-CB] PAYMENT-SERVICE unavailable for PNR {}", request.get("pnrNumber"));
        return Map.of("status", 503, "message", "Payment service unavailable (circuit breaker fallback)");
    }

    @Override
    public Map<String, Object> processRefund(Map<String, Object> request) {
        LOG.warn("[BOOKING-CB] PAYMENT-SERVICE unavailable for refund on PNR {}", request.get("pnrNumber"));
        return Map.of("status", 503, "message", "Refund queued (circuit breaker fallback)");
    }
}
