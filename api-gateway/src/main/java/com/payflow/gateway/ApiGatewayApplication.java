package com.payflow.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Put this in front of the monolith BEFORE you split anything (the "sprout" step of strangler fig).
 * Callers only ever talk to the gateway, so moving a context to a new service is a routing change,
 * not a client change.
 */
@SpringBootApplication
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
