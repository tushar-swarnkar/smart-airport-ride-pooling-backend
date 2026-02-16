package com.ridepooling.repository;

import com.ridepooling.model.Trip;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TripRepository extends MongoRepository<Trip, String> {

    // Find trips near a location with status IN_PROGRESS or CREATED
    List<Trip> findByCurrentLocationNearAndStatusAndDirection(Point location, Distance distance, Trip.TripStatus status,
            Trip.TripDirection direction);

    // Variant with status list
    List<Trip> findByCurrentLocationNearAndStatusInAndDirection(Point location, Distance distance,
            List<Trip.TripStatus> statuses, Trip.TripDirection direction);
}
