// ==========================================================================
// PASSENGER SERVICE APPLICATION
// Manages passenger profiles, addresses, saved travellers, and preferences
// ==========================================================================
package com.busreservation.passenger;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class PassengerServiceApplication {

    // Start Passenger Service on port 8082
    public static void main(String[] args) {
        SpringApplication.run(PassengerServiceApplication.class, args);
    }
}
