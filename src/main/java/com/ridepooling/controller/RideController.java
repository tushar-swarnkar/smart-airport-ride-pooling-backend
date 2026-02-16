package com.ridepooling.controller;

import com.ridepooling.dto.BookRideRequest;
import com.ridepooling.model.Ride;
import com.ridepooling.model.Trip;
import com.ridepooling.service.MatchingService;
import com.ridepooling.service.PricingService;
import com.ridepooling.repository.RideRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/rides")
@RequiredArgsConstructor
public class RideController {

    private final MatchingService matchingService;
    private final PricingService pricingService;
    private final RideRepository rideRepository;

    @PostMapping("/book")
    public ResponseEntity<Ride> bookRide(@RequestBody BookRideRequest request) {
        Ride ride = new Ride();
        ride.setUserId(request.getUserId());
        ride.setPickupLocation(new GeoJsonPoint(request.getPickupLon(), request.getPickupLat()));
        ride.setDropoffLocation(new GeoJsonPoint(request.getDropoffLon(), request.getDropoffLat()));
        ride.setRequestTime(LocalDateTime.now());
        ride.setStatus(Ride.RideStatus.REQUESTED);

        // Calculate estimated price (Solo for now, final price adjusted if shared)
        // double dist = geospatialUtil.calculateDistance... (Need refactor to access
        // util here or in service)
        // For simplicity, setting a default initial price
        ride.setPrice(100.0);

        Ride savedRide = rideRepository.save(ride);

        // Trigger matching (async in real world, sync here for simplicity/demo)
        Trip match = matchingService.matchRideToTrip(savedRide);

        // Fetch updated ride
        return ResponseEntity.ok(rideRepository.findById(savedRide.getId()).orElse(savedRide));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRide(@PathVariable String id) {
        return rideRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
