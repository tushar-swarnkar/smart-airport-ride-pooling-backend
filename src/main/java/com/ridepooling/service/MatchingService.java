package com.ridepooling.service;

import com.ridepooling.model.Ride;
import com.ridepooling.model.Trip;
import com.ridepooling.repository.RideRepository;
import com.ridepooling.repository.TripRepository;
import com.ridepooling.util.GeospatialUtil;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.Metrics;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final TripRepository tripRepository;
    private final RideRepository rideRepository;
    private final GeospatialUtil geospatialUtil;
        private final RedissonClient redissonClient;

    private static final double MAX_SEARCH_RADIUS_KM = 3.0;
    private static final double MAX_DETOUR_TOLERANCE = 1.3; // 30% max detour

    public Trip matchRideToTrip(Ride ride) {
        Point pickup = new Point(ride.getPickupLocation().getX(), ride.getPickupLocation().getY());

        // Find candidate trips nearby
        List<Trip> candidates = tripRepository.findByCurrentLocationNearAndStatusInAndDirection(
                pickup,
                new Distance(MAX_SEARCH_RADIUS_KM, Metrics.KILOMETERS),
                Arrays.asList(Trip.TripStatus.CREATED, Trip.TripStatus.IN_PROGRESS),
                determineDirection(ride) // Simplified direction logic
        );

        Trip bestTrip = null;
        double minDetourCost = Double.MAX_VALUE;

        for (Trip trip : candidates) {
            if (trip.getAvailableSeats() <= 0)
                continue;

            // Try to acquire lock for this trip to avoid race conditions
            RLock lock = redissonClient.getLock("trip:" + trip.getId());
            try {
                if (lock.tryLock(500, 2000, TimeUnit.MILLISECONDS)) {
                    // Re-fetch trip to ensure fresh state
                    Trip freshTrip = tripRepository.findById(trip.getId()).orElse(null);
                    if (freshTrip == null || freshTrip.getAvailableSeats() <= 0)
                        continue;

                    double cost = calculateDetourCost(freshTrip, ride);
                    if (cost < minDetourCost) {
                        minDetourCost = cost;
                        bestTrip = freshTrip;
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }

        if (bestTrip != null) {
            return assignRideToTrip(ride, bestTrip);
        } else {
            return createNewTrip(ride);
        }
    }

    private Trip createNewTrip(Ride ride) {
        Trip trip = new Trip();
        trip.setStatus(Trip.TripStatus.CREATED);
        trip.setAvailableSeats(3); // Assuming 4 seater cab - 1
        trip.setRideIds(new ArrayList<>(Arrays.asList(ride.getId())));
        trip.setCurrentLocation(ride.getPickupLocation());
        trip.setDirection(determineDirection(ride));

        // Initial route: Pickup -> Dropoff
        // In a real system, we'd persist the ordered waypoints

        ride.setStatus(Ride.RideStatus.MATCHED);

        Trip savedTrip = tripRepository.save(trip);
        ride.setTripId(savedTrip.getId());
        rideRepository.save(ride);
        return savedTrip;
    }

    private Trip assignRideToTrip(Ride ride, Trip trip) {
        RLock lock = redissonClient.getLock("trip:" + trip.getId());
        try {
            lock.lock();
            // Double check
            Trip freshTrip = tripRepository.findById(trip.getId()).orElseThrow();
            if (freshTrip.getAvailableSeats() <= 0)
                return createNewTrip(ride);

            freshTrip.getRideIds().add(ride.getId());
            freshTrip.setAvailableSeats(freshTrip.getAvailableSeats() - 1);

            ride.setStatus(Ride.RideStatus.MATCHED);
            ride.setTripId(freshTrip.getId());
            rideRepository.save(ride);

            return tripRepository.save(freshTrip);
        } finally {
            lock.unlock();
        }
    }

    private double calculateDetourCost(Trip trip, Ride ride) {
        // Simplified Logic:
        // 1. Calculate current trip distance
        // 2. Calculate new trip distance with p/d inserted
        // 3. Return difference

        // NOTE: A full TSP implementation is complex.
        // For this assignment, we use a greedy heuristic:
        // Cost = Distance(TripLocation, Pickup) + Distance(Pickup, Dropoff)
        // Check if this fits within tolerance vs direct distance.

        Point tripLoc = new Point(trip.getCurrentLocation().getX(), trip.getCurrentLocation().getY());
        Point pickup = new Point(ride.getPickupLocation().getX(), ride.getPickupLocation().getY());
        Point dropoff = new Point(ride.getDropoffLocation().getX(), ride.getDropoffLocation().getY());

        double distToPickup = geospatialUtil.calculateDistance(tripLoc, pickup);
        double tripDist = geospatialUtil.calculateDistance(pickup, dropoff);

        return distToPickup + tripDist;
    }

    private Trip.TripDirection determineDirection(Ride ride) {
        // Mock logic: if dropoff is near "Airport Coordinates", it's TO_AIRPORT
        // For simplicity, let's assume all rides are TO_AIRPORT for the demo or random
        return Trip.TripDirection.TO_AIRPORT;
    }
}
