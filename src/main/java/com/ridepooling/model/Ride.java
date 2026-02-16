package com.ridepooling.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "rides")
public class Ride {
    @Id
    private String id;
    private String userId;
    private GeoJsonPoint pickupLocation;
    private GeoJsonPoint dropoffLocation;
    private RideStatus status;
    private Double price;
    private LocalDateTime requestTime;
    private String tripId; // Assigned trip

    public enum RideStatus {
        REQUESTED, MATCHED, COMPLETED, CANCELLED
    }
}
