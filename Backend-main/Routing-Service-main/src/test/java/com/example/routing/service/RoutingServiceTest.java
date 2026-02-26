package com.example.routing.service;

import com.example.routing.dto.RouteRequest;
import com.example.routing.dto.RouteResponse;
import com.example.routing.dto.RoutePoint;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RoutingServiceTest {

    @Autowired
    private RoutingService routingService;

    @Test
    public void testCalculateOptimalRouteWithHaversine() {
        // Create request
        RouteRequest request = new RouteRequest();
        request.setRideId("test-ride-123");
        // Coordinates for Heidelberg
        request.setPickupLatitude(49.41461);
        request.setPickupLongitude(8.681495);
        request.setDropoffLatitude(49.420318);
        request.setDropoffLongitude(8.687872);

        // Execute
        RouteResponse response = routingService.calculateOptimalRoute(request);

        // Verify response is populated
        assertNotNull(response);
        assertNotNull(response.getRoutePoints());
        assertFalse(response.getRoutePoints().isEmpty());

        List<RoutePoint> points = response.getRoutePoints();
        System.out.println("Route points count: " + points.size());
        System.out.println("Total distance: " + response.getTotalDistance() + " km");
        System.out.println("Estimated duration: " + response.getEstimatedDuration() + " s");

        // Haversine generates: 1 pickup + 3 intermediate waypoints + 1 dropoff = 5
        assertEquals(5, points.size(), "Expected 5 route points (pickup + 3 waypoints + dropoff)");

        // Verify pickup coordinates match
        RoutePoint start = points.get(0);
        assertEquals(49.41461, start.getLatitude(), 0.01);
        assertEquals(8.681495, start.getLongitude(), 0.01);

        // Verify dropoff coordinates match
        RoutePoint end = points.get(points.size() - 1);
        assertEquals(49.420318, end.getLatitude(), 0.01);
        assertEquals(8.687872, end.getLongitude(), 0.01);

        // Verify distance is reasonable (Heidelberg coords are ~0.8 km apart)
        assertTrue(response.getTotalDistance() > 0, "Distance should be positive");
        assertTrue(response.getTotalDistance() < 5, "Distance should be less than 5 km for nearby points");

        // Verify duration is positive
        assertTrue(response.getEstimatedDuration() > 0, "Duration should be positive");
    }

    @Test
    public void testHaversineDistance() {
        // Test the Haversine formula directly
        // Known distance: New York (40.7128, -74.0060) to London (51.5074, -0.1278) ≈
        // 5,570 km
        double distance = routingService.haversineDistance(40.7128, -74.0060, 51.5074, -0.1278);
        assertEquals(5570, distance, 50, "NY to London should be ~5,570 km");
    }
}
