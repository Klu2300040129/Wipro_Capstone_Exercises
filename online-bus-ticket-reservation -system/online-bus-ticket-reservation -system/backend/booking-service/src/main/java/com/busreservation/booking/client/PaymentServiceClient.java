// ==========================================================================
// PAYMENT SERVICE OPENFEIGN CLIENT
// ==========================================================================
package com.busreservation.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "PAYMENT-SERVICE", fallback = PaymentClientFallback.class)
public interface PaymentServiceClient {

    @PostMapping("/api/payments/process")
    Map<String, Object> processPayment(@RequestBody Map<String, Object> request);

    @PostMapping("/api/payments/refund")
    Map<String, Object> processRefund(@RequestBody Map<String, Object> request);
}
