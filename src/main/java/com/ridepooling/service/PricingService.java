package com.ridepooling.service;

import org.springframework.stereotype.Service;

@Service
public class PricingService {

    private static final double BASE_FARE = 50.0;
    private static final double COST_PER_KM = 12.0;
    private static final double SHARED_DISCOUNT = 0.75;

    public double calculatePrice(double distanceInKm, boolean isShared) {
        double price = BASE_FARE + (distanceInKm * COST_PER_KM);
        if (isShared) {
            price *= SHARED_DISCOUNT;
        }
        return Math.round(price * 100.0) / 100.0;
    }
}
