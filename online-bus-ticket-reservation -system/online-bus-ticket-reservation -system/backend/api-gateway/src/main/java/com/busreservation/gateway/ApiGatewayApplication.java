// ==========================================================================
// API GATEWAY APPLICATION
// Single entry point routing all client requests to registered microservices
// ==========================================================================
package com.busreservation.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    // Start Spring Cloud Gateway on port 8080
    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
