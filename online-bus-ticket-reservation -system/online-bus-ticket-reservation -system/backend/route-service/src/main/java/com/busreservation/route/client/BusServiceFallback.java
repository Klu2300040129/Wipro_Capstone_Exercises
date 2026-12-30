// ==========================================================================
// BUS SERVICE CIRCUIT BREAKER FALLBACK
// Returns graceful fallback metadata when BUS-SERVICE is unreachable
// ==========================================================================
package com.busreservation.route.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class BusServiceFallback implements BusServiceClient {

    private static final Logger LOG = LoggerFactory.getLogger(BusServiceFallback.class);

    @Override
    public Map<String, Object> getBusById(Long id) {
        LOG.warn("[ROUTE-CB] BUS-SERVICE unavailable for busId={}, serving fallback", id);
        Map<String, Object> fallback = new LinkedHashMap<>();
        fallback.put("status", 503);
        fallback.put("message", "Bus service temporarily unavailable (circuit breaker fallback)");
        fallback.put("data", null);
        return fallback;
    }
}
