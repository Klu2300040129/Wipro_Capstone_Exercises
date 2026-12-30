// ==========================================================================
// AUTH SERVICE APPLICATION
// Handles user registration, login, BCrypt hashing, JWT tokens, and RBAC
// ==========================================================================
package com.busreservation.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    // Start Auth Service on port 8081
    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
