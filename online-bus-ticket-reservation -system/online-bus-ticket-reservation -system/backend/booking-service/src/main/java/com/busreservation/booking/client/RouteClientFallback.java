// ==========================================================================
// ROUTE SERVICE CIRCUIT BREAKER FALLBACK
// ==========================================================================
package com.busreservation.booking.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class RouteClientFallback implements RouteServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(RouteClientFallback.class);

    @Override
    public Map<String, Object> reserveSeats(Long id, int count) {
        LOG.warn("[BOOKING-CB] ROUTE-SERVICE unavailable while reserving {} seats on schedule {}", count, id);
        return Map.of("status", 503, "message", "Route seat sync deferred (circuit breaker fallback)");
    }

    @Override
    public Map<String, Object> releaseSeats(Long id, int count) {
        LOG.warn("[BOOKING-CB] ROUTE-SERVICE unavailable while releasing {} seats on schedule {}", count, id);
        return Map.of("status", 503, "message", "Route seat release deferred (circuit breaker fallback)");
    }
}
