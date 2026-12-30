// ==========================================================================
// PAYMENT SERVICE APPLICATION
// Processes ticket payments, generates transaction refs, handles refunds
// ==========================================================================
package com.busreservation.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class PaymentServiceApplication {

    // Start Payment Service on port 8086
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
