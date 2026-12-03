package com.priceguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Entry point for the Price Guard application.
 *
 * @SpringBootApplication combines three annotations:
 *   - @Configuration     → Marks this class as a source of bean definitions
 *   - @EnableAutoConfiguration → Auto-configures beans based on classpath dependencies
 *   - @ComponentScan     → Scans com.priceguard and sub-packages for Spring components
 *
 * @EnableScheduling activates support for @Scheduled methods (used by the price-check scheduler).
 */
@SpringBootApplication
@EnableScheduling
public class PriceGuardApplication {

    public static void main(String[] args) {
        SpringApplication.run(PriceGuardApplication.class, args);
    }
}
