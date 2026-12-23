package com.payflow.notificationservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * The same Notification code, now its own process. It carries no dependency on any other context,
 * which is the test of whether the extraction was done properly.
 */
@SpringBootApplication(scanBasePackages = "com.payflow")
@EntityScan("com.payflow.notification")
@EnableJpaRepositories("com.payflow.notification")
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}
