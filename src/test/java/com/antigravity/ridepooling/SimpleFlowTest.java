package com.antigravity.ridepooling;

import com.antigravity.ridepooling.dto.BookRideRequest;
import com.antigravity.ridepooling.model.Cab;
import com.antigravity.ridepooling.repository.CabRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SimpleFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CabRepository cabRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    public void setup() {
        cabRepository.deleteAll();

        // Setup: Create an available cab
        Cab cab = new Cab();
        cab.setDriverName("Driver John");
        cab.setAvailable(true);
        cab.setCapacity(4);
        cab.setLocation(new GeoJsonPoint(77.5946, 12.9716)); // Exact Pickup location
        cabRepository.save(cab);
    }

    @Test
    public void testEndToEndFlow() throws Exception {
        // 1. User books a ride at the same location as the cab
        BookRideRequest request = new BookRideRequest();
        request.setUserId("simple-user");
        request.setPickupLon(77.5946);
        request.setPickupLat(12.9716);
        request.setDropoffLon(77.7066);
        request.setDropoffLat(13.1986);

        // 2. Perform Request and Expect "MATCHED"
        mockMvc.perform(post("/api/rides/book")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("MATCHED"))
                .andExpect(jsonPath("$.tripId").exists());

        // NOTE: The jsonPath check might need adjustment depending on your exact
        // Controller return type.
        // If Controller returns RequestBody directly: use "$.status"
        // If Controller returns ResponseEntity<Ride>: use "$.status"
    }
}
