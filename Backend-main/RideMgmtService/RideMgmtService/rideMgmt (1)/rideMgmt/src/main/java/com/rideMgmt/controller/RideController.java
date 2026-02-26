package com.rideMgmt.controller;

import com.rideMgmt.dto.CreateRideRequest;
import com.rideMgmt.dto.RouteUpdateRequest;
import com.rideMgmt.model.Ride;
import com.rideMgmt.service.RideService;
import com.rideMgmt.client.UserServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.rideMgmt.dto.RidePricingUpdateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/rides")
public class RideController {

    private static final Logger logger = LoggerFactory.getLogger(RideController.class);
    private final RideService rideService;
    
    @Autowired(required = false)
    private UserServiceClient userServiceClient;
    
    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    // Create ride from JSON body: { "userId": 5, "pickup": "...", "dropoff": "..." }
    @PostMapping
    public ResponseEntity<Ride> createRide(@RequestBody CreateRideRequest req) {
        logger.info("=== CREATE RIDE REQUEST ===");
        logger.info("User ID: {}", req.getUserId());
        logger.info("Fare: {}", req.getFare());
        logger.info("Ride Type: {}", req.getRideType());
        logger.info("Pickup: {}", req.getPickup());
        logger.info("Dropoff: {}", req.getDropoff());
        
        // Fetch user email from User Service if not provided
        if (req.getUserEmail() == null || req.getUserEmail().isEmpty()) {
            try {
                if (userServiceClient != null && req.getUserId() != null) {
                    logger.info("Fetching user email from User Service for userId: {}", req.getUserId());
                    UserServiceClient.UserResponse user = userServiceClient.getUserById(req.getUserId());
                    if (user != null && user.getEmail() != null) {
                        req.setUserEmail(user.getEmail());
                        logger.info("✅ User email fetched: {}", user.getEmail());
                    } else {
                        logger.warn("⚠️ User Service returned no email for userId: {}", req.getUserId());
                        req.setUserEmail("user@example.com"); // Fallback
                    }
                } else {
                    logger.warn("⚠️ UserServiceClient not available or userId is null");
                    req.setUserEmail("user@example.com"); // Fallback
                }
            } catch (Exception e) {
                logger.error("❌ Failed to fetch user email: {}", e.getMessage());
                req.setUserEmail("user@example.com"); // Fallback
            }
        }
        
        logger.info("Final userEmail: {}", req.getUserEmail());
        logger.info("===========================");
        
        Ride newRide = rideService.createRide(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(newRide);
    }

    @GetMapping
    public ResponseEntity<List<Ride>> getAllRides() {
        return ResponseEntity.ok(rideService.getAllRides());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ride> getRideById(@PathVariable Long id) {
        Ride ride = rideService.getRideById(id);
        return (ride != null) ? ResponseEntity.ok(ride) : ResponseEntity.notFound().build();
    }

    // This matches the call your UserService makes: GET /rides/user/{userId}
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Ride>> getRidesByUser(@PathVariable Long userId) {
        List<Ride> rides = rideService.getRidesByUserId(userId);
        return ResponseEntity.ok(rides);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ride> updateRide(@PathVariable Long id, @RequestBody Ride rideDetails) {
        Ride updatedRide = rideService.updateRide(id, rideDetails);
        return (updatedRide != null) ? ResponseEntity.ok(updatedRide) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRide(@PathVariable Long id) {
        rideService.deleteRide(id);
        return ResponseEntity.noContent().build();
    }

 // ...

 @PatchMapping("/{id}/pricing")
 public ResponseEntity<Ride> updatePricing(@PathVariable Long id,
                                           @RequestBody RidePricingUpdateRequest pricing) {
     Ride updated = rideService.updatePricing(id, pricing.getDistanceKm(), pricing.getFare());
     return (updated != null) ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
 }
 
 /**
  * Update ride with route information from Routing Service
  * PATCH /rides/{id}/route
  * Request body: { "routeId": "...", "estimatedDurationSeconds": 1200, "distanceKm": 8.45 }
  */
 @PatchMapping("/{id}/route")
 public ResponseEntity<Ride> updateRouteInfo(@PathVariable Long id,
                                             @RequestBody RouteUpdateRequest routeUpdate) {
     Ride updated = rideService.updateRouteInfo(id, routeUpdate.getRouteId(), 
                                                    routeUpdate.getEstimatedDurationSeconds(), 
                                                    routeUpdate.getDistanceKm());
     return (updated != null) ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
 }

 /**
  * Update ride status (e.g., for cancelling rides)
  * PATCH /rides/{id}/status
  * Request body: { "status": "CANCELLED" }
  */
 @PatchMapping("/{id}/status")
 public ResponseEntity<Ride> updateStatus(@PathVariable Long id,
                                          @RequestBody java.util.Map<String, String> statusUpdate) {
     String status = statusUpdate.get("status");
     if (status == null || status.isEmpty()) {
         return ResponseEntity.badRequest().build();
     }
     Ride updated = rideService.updateStatus(id, status);
     return (updated != null) ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
 }
    
}