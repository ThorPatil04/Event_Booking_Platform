package com.eventbooking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class EventBookingPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(EventBookingPlatformApplication.class, args);
    }
}
