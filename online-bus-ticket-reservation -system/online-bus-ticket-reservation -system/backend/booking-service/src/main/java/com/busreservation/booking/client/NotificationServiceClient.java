// ==========================================================================
// NOTIFICATION SERVICE OPENFEIGN CLIENT (Direct Fallback)
// Ensures notifications are stored even when Kafka broker is not running
// ==========================================================================
package com.busreservation.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "NOTIFICATION-SERVICE", fallback = NotificationClientFallback.class)
public interface NotificationServiceClient {

    @PostMapping("/api/notifications/dispatch")
    Map<String, Object> dispatch(@RequestBody Map<String, Object> notification);
}
