package com.antigravity.ridepooling.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    public void testSoloRidePrice() {
        // Base(50) + 10km * 12 = 170
        double price = pricingService.calculatePrice(10.0, false);
        assertEquals(170.0, price, 0.01);
    }

    @Test
    public void testSharedRidePrice() {
        // (Base(50) + 10km * 12) * 0.75 = 127.5
        double price = pricingService.calculatePrice(10.0, true);
        assertEquals(127.5, price, 0.01);
    }
}
