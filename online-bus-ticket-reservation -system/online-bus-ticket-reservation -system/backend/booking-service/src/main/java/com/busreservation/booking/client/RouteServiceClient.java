// ==========================================================================
// ROUTE SERVICE OPENFEIGN CLIENT
// ==========================================================================
package com.busreservation.booking.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(name = "ROUTE-SERVICE", fallback = RouteClientFallback.class)
public interface RouteServiceClient {

    @PostMapping("/api/schedules/{id}/reserve")
    Map<String, Object> reserveSeats(@PathVariable("id") Long id, @RequestParam("count") int count);

    @PostMapping("/api/schedules/{id}/release")
    Map<String, Object> releaseSeats(@PathVariable("id") Long id, @RequestParam("count") int count);
}
