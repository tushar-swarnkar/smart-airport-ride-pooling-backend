package com.antigravity.ridepooling;

import com.antigravity.ridepooling.dto.BookRideRequest;
import com.antigravity.ridepooling.model.Ride;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RideBookingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    public void testConcurrentRideBookings() throws InterruptedException {
        int numberOfUsers = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(20);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 0; i < numberOfUsers; i++) {
            final int userId = i;
            executorService.submit(() -> {
                try {
                    BookRideRequest request = new BookRideRequest();
                    request.setUserId("user-" + userId);
                    request.setPickupLat(12.9716 + (Math.random() * 0.01));
                    request.setPickupLon(77.5946 + (Math.random() * 0.01));
                    request.setDropoffLat(13.1986);
                    request.setDropoffLon(77.7066);

                    mockMvc.perform(post("/api/rides/book")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                            .andExpect(status().isOk());

                    successCount.incrementAndGet();
                } catch (Exception e) {
                    failureCount.incrementAndGet();
                    e.printStackTrace();
                }
            });
        }

        executorService.shutdown();
        executorService.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Total Requests: " + numberOfUsers);
        System.out.println("Success: " + successCount.get());
        System.out.println("Failures: " + failureCount.get());

        // Assert that we processed all requests successfully
        assert (successCount.get() == numberOfUsers);
    }
}
