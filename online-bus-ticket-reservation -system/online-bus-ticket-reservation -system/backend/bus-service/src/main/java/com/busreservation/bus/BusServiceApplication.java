// ==========================================================================
// BUS SERVICE APPLICATION
// Manages bus operators, fleet inventory, amenities, and seat layouts
// ==========================================================================
package com.busreservation.bus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class BusServiceApplication {

    // Start Bus Service on port 8083
    public static void main(String[] args) {
        SpringApplication.run(BusServiceApplication.class, args);
    }
}
