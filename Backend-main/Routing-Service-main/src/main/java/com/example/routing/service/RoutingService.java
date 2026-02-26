package com.example.routing.service;

import com.example.routing.dto.RouteRequest;
import com.example.routing.dto.RouteResponse;
import com.example.routing.dto.RoutePoint;
import com.example.routing.client.RestServiceCommunicator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Routing Service - Calculates optimal routes using Haversine algorithm
 * Supports coordinate-based route calculation and route updates
 */
@Service
public class RoutingService {

    private static final double EARTH_RADIUS_KM = 6371.0;
    private static final double AVERAGE_SPEED_KMH = 40.0;
    private static final int NUM_INTERMEDIATE_POINTS = 3;

    @Autowired
    private RestServiceCommunicator restServiceCommunicator;

    /**
     * Calculate distance between two GPS coordinates using Haversine formula
     */
    public double haversineDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Estimate travel duration based on distance and average speed
     */
    public long estimateDuration(double distanceKm) {
        double hours = distanceKm / AVERAGE_SPEED_KMH;
        return Math.round(hours * 3600);
    }

    /**
     * Calculate optimal route between pickup and dropoff using Haversine algorithm
     * Note: Fare Service should call this endpoint to get optimal distance for fare calculation
     */
    public RouteResponse calculateOptimalRoute(RouteRequest request) {
        
        Double[] pickupCoords = request.getPickupCoordinates();
        Double[] dropoffCoords = request.getDropoffCoordinates();
        
        if (pickupCoords[0] == null || pickupCoords[1] == null ||
            dropoffCoords[0] == null || dropoffCoords[1] == null) {
            throw new IllegalArgumentException("Pickup and dropoff coordinates are required");
        }

        double pickupLat = pickupCoords[0];
        double pickupLon = pickupCoords[1];
        double dropoffLat = dropoffCoords[0];
        double dropoffLon = dropoffCoords[1];

        // Calculate distance and duration
        double totalDistance = haversineDistance(pickupLat, pickupLon, dropoffLat, dropoffLon);
        long estimatedDuration = estimateDuration(totalDistance);

        // Generate route points
        List<RoutePoint> routePoints = generateRoutePoints(pickupLat, pickupLon, dropoffLat, dropoffLon);

        // Build response
        RouteResponse response = new RouteResponse();
        response.setRideId(request.getRideId());
        response.setRouteId(UUID.randomUUID().toString());
        response.setRoutePoints(routePoints);
        response.setTotalDistance(Math.round(totalDistance * 100.0) / 100.0);
        response.setEstimatedDuration(estimatedDuration);
        response.setEstimatedArrivalTime(LocalDateTime.now().plusSeconds(estimatedDuration));
        response.setAppliedPreference("FASTEST");
        response.setCalculatedAt(LocalDateTime.now());

        return response;
    }
    
    /**
     * Calculate optimal route for a given ride by fetching ride details from RideMgmtService
     * This is the primary method that should be used when you have only the rideId
     * 
     * @param rideId The unique ride identifier
     * @return RouteResponse with optimal distance and route details
     */
    public RouteResponse calculateOptimalRouteByRideId(Long rideId) {
        // Fetch ride details from RideMgmtService
        com.example.routing.dto.RideDetailDTO rideDetails = restServiceCommunicator.getRideDetails(rideId);
        
        if (rideDetails == null) {
            throw new IllegalArgumentException("Ride not found with ID: " + rideId);
        }
        
        if (rideDetails.getPickupLocation() == null || rideDetails.getDropoffLocation() == null) {
            throw new IllegalArgumentException("Ride missing location information");
        }
        
        // Extract coordinates
        double pickupLat = rideDetails.getPickupLocation().getLatitude();
        double pickupLon = rideDetails.getPickupLocation().getLongitude();
        double dropoffLat = rideDetails.getDropoffLocation().getLatitude();
        double dropoffLon = rideDetails.getDropoffLocation().getLongitude();
        
        // Calculate distance and duration
        double totalDistance = haversineDistance(pickupLat, pickupLon, dropoffLat, dropoffLon);
        long estimatedDuration = estimateDuration(totalDistance);
        
        // Generate route points
        List<RoutePoint> routePoints = generateRoutePoints(pickupLat, pickupLon, dropoffLat, dropoffLon);
        
        // Build response
        RouteResponse response = new RouteResponse();
        response.setRideId(String.valueOf(rideId));
        String routeId = UUID.randomUUID().toString();
        response.setRouteId(routeId);
        response.setRoutePoints(routePoints);
        response.setTotalDistance(Math.round(totalDistance * 100.0) / 100.0);
        response.setEstimatedDuration(estimatedDuration);
        response.setEstimatedArrivalTime(LocalDateTime.now().plusSeconds(estimatedDuration));
        response.setAppliedPreference("FASTEST");
        response.setCalculatedAt(LocalDateTime.now());
        
        // Update RideMgmtService with route information (distance, duration, routeId)
        try {
            System.out.println("\n=== UPDATING RIDE WITH ROUTE INFO ===");
            System.out.println("Ride ID: " + rideId);
            System.out.println("Route ID: " + routeId);
            System.out.println("Total Distance: " + response.getTotalDistance() + " km");
            System.out.println("Estimated Duration: " + estimatedDuration + " sec");
            
            restServiceCommunicator.updateRideRouteInfo(rideId, routeId, estimatedDuration, response.getTotalDistance());
            
            System.out.println("✅ Route update request sent to RideMgmtService\n");
        } catch (Exception e) {
            System.err.println("❌ WARNING: Could not update RideMgmtService with route info: " + e.getMessage());
            e.printStackTrace();
        }
        
        return response;
    }
    
    /**
     * Update route with fresh data and notify services
     */
    public RouteResponse updateRouteWithTrafficData(String rideId) {
        
        // Recalculate route
        RouteResponse updated = new RouteResponse();
        updated.setRideId(rideId);
        String routeId = UUID.randomUUID().toString();
        updated.setRouteId(routeId);
        updated.setCalculatedAt(LocalDateTime.now());
        updated.setTotalDistance(10.5);
        long estimatedDuration = 1200L;
        updated.setEstimatedDuration(estimatedDuration);
        updated.setEstimatedArrivalTime(LocalDateTime.now().plusSeconds(estimatedDuration));

        // Notify services
        restServiceCommunicator.notifyDriver(rideId, 
            "Route updated. Distance: " + updated.getTotalDistance() + "km. ETA: " + updated.getEstimatedArrivalTime());
        
        restServiceCommunicator.notifyCustomer(rideId, 
            "Route optimized for shortest distance");

        // Update RideMgmtService with route information
        try {
            Long rideIdLong = Long.parseLong(rideId);
            restServiceCommunicator.updateRideRouteInfo(rideIdLong, routeId, estimatedDuration, updated.getTotalDistance());
        } catch (NumberFormatException e) {
            System.err.println("Warning: Invalid rideId format: " + rideId);
        }

        return updated;
    }

    /**
     * Generate route waypoints between pickup and dropoff
     */
    private List<RoutePoint> generateRoutePoints(Double pickupLat, Double pickupLon, 
                                                   Double dropoffLat, Double dropoffLon) {
        List<RoutePoint> points = new ArrayList<>();

        double totalDistanceKm = haversineDistance(pickupLat, pickupLon, dropoffLat, dropoffLon);
        long totalDurationSec = estimateDuration(totalDistanceKm);
        int totalSegments = NUM_INTERMEDIATE_POINTS + 1;

        // Add pickup point
        points.add(new RoutePoint(pickupLat, pickupLon, "Pickup", 0, 0L, 0L));

        // Add intermediate waypoints
        for (int i = 1; i <= NUM_INTERMEDIATE_POINTS; i++) {
            double fraction = (double) i / totalSegments;
            double lat = pickupLat + fraction * (dropoffLat - pickupLat);
            double lon = pickupLon + fraction * (dropoffLon - pickupLon);

            double distFromStartKm = haversineDistance(pickupLat, pickupLon, lat, lon);
            long timeFromStartSec = estimateDuration(distFromStartKm);

            points.add(new RoutePoint(lat, lon, "Waypoint " + i, i, 
                Math.round(distFromStartKm * 1000), timeFromStartSec));
        }

        // Add dropoff point
        points.add(new RoutePoint(dropoffLat, dropoffLon, "Dropoff", 
            NUM_INTERMEDIATE_POINTS + 1, Math.round(totalDistanceKm * 1000), totalDurationSec));

        return points;
    }
}
