// ==========================================================================
// BOOKING SERVICE APPLICATION
// Orchestrates seat reservation, booking, payment, cancellation, and e-tickets
// ==========================================================================
package com.busreservation.booking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class BookingServiceApplication {

    // Start Booking Service on port 8085
    public static void main(String[] args) {
        SpringApplication.run(BookingServiceApplication.class, args);
    }
}
