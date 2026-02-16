package com.ridepooling.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexed;
import org.springframework.data.mongodb.core.index.GeoSpatialIndexType;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Document(collection = "trips")
public class Trip {
    @Id
    private String id;
    private String cabId;

    // Ordered list of ride IDs that are currently part of this trip
    private List<String> rideIds = new ArrayList<>();

    @GeoSpatialIndexed(type = GeoSpatialIndexType.GEO_2DSPHERE)
    private GeoJsonPoint currentLocation; // Updated real-time

    private TripStatus status;
    private int availableSeats;

    // For simple direction matching (e.g., "AIRPORT", "CITY")
    private TripDirection direction;

    public enum TripStatus {
        CREATED, IN_PROGRESS, COMPLETED
    }

    public enum TripDirection {
        TO_AIRPORT, FROM_AIRPORT
    }
}
