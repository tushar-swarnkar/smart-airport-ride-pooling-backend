package com.antigravity.ridepooling.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.geo.Point;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GeospatialUtilTest {

    private final GeospatialUtil geospatialUtil = new GeospatialUtil();

    @Test
    public void testDistanceCalculation() {
        Point p1 = new Point(77.5946, 12.9716); // Bangalore
        Point p2 = new Point(77.6000, 12.9800); // Nearby

        double distance = geospatialUtil.calculateDistance(p1, p2);

        // Expected distance approx 1km (checking strictly > 0 and sane value)
        // Manual Haversine check for these coords is ~1.08km
        assertEquals(1.08, distance, 0.1);
    }
}
