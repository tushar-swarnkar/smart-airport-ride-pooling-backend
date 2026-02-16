package com.ridepooling.dto;

import lombok.Data;

@Data
public class BookRideRequest {
    private String userId;
    private double pickupLat;
    private double pickupLon;
    private double dropoffLat;
    private double dropoffLon;
}
