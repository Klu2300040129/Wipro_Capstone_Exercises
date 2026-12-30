// ==========================================================================
// EUREKA SERVER APPLICATION
// Central service discovery registry for all bus reservation microservices
// ==========================================================================
package com.busreservation.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    // Start Eureka Discovery Server on port 8761
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
