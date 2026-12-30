// ==========================================================================
// BUS SERVICE OPENFEIGN CLIENT
// Fetches live bus metadata from BUS-SERVICE through Eureka LoadBalancer
// ==========================================================================
package com.busreservation.route.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "BUS-SERVICE", fallback = BusServiceFallback.class)
public interface BusServiceClient {

    @GetMapping("/api/buses/{id}")
    Map<String, Object> getBusById(@PathVariable("id") Long id);
}
