package com.payflow.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * The monolith's single deployable. It is the "composition root": the only place that knows about
 * every module at once, and the only place allowed to wire a port to its implementation.
 */
@SpringBootApplication(scanBasePackages = "com.payflow")
@EntityScan("com.payflow")
@EnableJpaRepositories("com.payflow")
public class PayFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayFlowApplication.class, args);
    }
}
