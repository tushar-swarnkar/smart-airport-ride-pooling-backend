package com.ridepooling.controller;

import com.ridepooling.dto.UpdateCabLocationRequest;
import com.ridepooling.model.Cab;
import com.ridepooling.repository.CabRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cabs")
@RequiredArgsConstructor
public class CabController {

    private final CabRepository cabRepository;

    @PostMapping("/")
    public ResponseEntity<Cab> registerCab(@RequestBody Cab cab) {
        return ResponseEntity.ok(cabRepository.save(cab));
    }

    @PatchMapping("/{id}/location")
    public ResponseEntity<Cab> updateLocation(@PathVariable String id, @RequestBody UpdateCabLocationRequest request) {
        return cabRepository.findById(id)
                .map(cab -> {
                    cab.setLocation(new GeoJsonPoint(request.getLon(), request.getLat()));
                    return ResponseEntity.ok(cabRepository.save(cab));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}
