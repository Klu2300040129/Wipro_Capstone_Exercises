// ==========================================================================
// NOTIFICATION SERVICE APPLICATION
// Consumes Kafka events and stores passenger notification history
// ==========================================================================
package com.busreservation.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class NotificationServiceApplication {

    // Start Notification Service on port 8087
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
