package com.priceguard;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test — verifies the Spring application context loads
 * without errors (all beans wire correctly).
 */
@SpringBootTest
class PriceGuardApplicationTests {

    @Test
    void contextLoads() {
        // If the context loads without exceptions, the test passes.
    }
}
