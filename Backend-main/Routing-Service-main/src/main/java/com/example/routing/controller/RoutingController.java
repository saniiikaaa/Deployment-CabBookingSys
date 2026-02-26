package com.example.routing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.routing.dto.RouteRequest;
import com.example.routing.dto.RouteResponse;
import com.example.routing.dto.CalculateByRideRequest;
import com.example.routing.service.RoutingService;

/**
 * REST Controller for Routing Service
 * Calculates optimal routes for the cab booking system
 * The Fare Service calls this endpoint to get optimal distance for fare calculation
 */
@RestController
@RequestMapping("/routes")
public class RoutingController {
    
    @Autowired
    private RoutingService routingService;

    /**
     * Calculate optimal route with provided coordinates
     * Called by: Fare Service (to get optimal distance for fare calculation)
     *           Clients (to get route information)
     * POST /api/v1/routes/calculate
     */
    @PostMapping("/calculate")
    public ResponseEntity<RouteResponse> calculateRoute(@RequestBody RouteRequest routeRequest) {
        try {
            RouteResponse response = routingService.calculateOptimalRoute(routeRequest);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Calculate optimal route for a given ride by fetching ride details from RideMgmtService
     * This is the RECOMMENDED endpoint - just provide rideId and it fetches locations automatically
     * 
     * POST /api/v1/routes/calculate/byRideId
     * Request body: { "rideId": "123" }
     * 
     * Returns: RouteResponse with optimal distance and route details
     */
    @PostMapping("/calculate/byRideId")
    public ResponseEntity<RouteResponse> calculateRouteByRideId(@RequestBody CalculateByRideRequest request) {
        try {
            if (request.getRideId() == null || request.getRideId().isEmpty()) {
                return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
            }
            Long rideId = Long.parseLong(request.getRideId());
            RouteResponse response = routingService.calculateOptimalRouteByRideId(rideId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Update route in real-time
     * PUT /api/v1/routes/rides/{rideId}/update
     */
    @PutMapping("/rides/{rideId}/update")
    public ResponseEntity<RouteResponse> updateRouteRealtime(@PathVariable String rideId) {
        try {
            RouteResponse response = routingService.updateRouteWithTrafficData(rideId);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Health check endpoint
     * GET /api/v1/routes/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return new ResponseEntity<>("Routing Service is healthy", HttpStatus.OK);
    }
}
