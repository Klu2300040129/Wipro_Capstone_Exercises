// ==========================================================================
// NOTIFICATION SERVICE FALLBACK
// ==========================================================================
package com.busreservation.booking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class NotificationClientFallback implements NotificationServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(NotificationClientFallback.class);

    @Override
    public Map<String, Object> dispatch(Map<String, Object> notification) {
        LOG.warn("[BOOKING-CB] NOTIFICATION-SERVICE unreachable for {}", notification.get("recipientEmail"));
        return Map.of("status", 503, "message", "Notification deferred");
    }
}
