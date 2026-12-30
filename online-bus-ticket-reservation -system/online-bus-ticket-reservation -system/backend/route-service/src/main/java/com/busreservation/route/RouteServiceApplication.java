// ==========================================================================
// ROUTE SERVICE APPLICATION
// Manages routes, stops, schedules, search, and Feign + Resilience4J calls
// ==========================================================================
package com.busreservation.route;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class RouteServiceApplication {

    // Start Route Service on port 8084
    public static void main(String[] args) {
        SpringApplication.run(RouteServiceApplication.class, args);
    }
}
