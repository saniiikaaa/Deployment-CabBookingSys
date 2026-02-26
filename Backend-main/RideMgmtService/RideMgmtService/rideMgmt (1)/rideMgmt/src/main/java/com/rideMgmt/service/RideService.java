package com.rideMgmt.service;

import com.rideMgmt.dto.CreateRideRequest;
import com.rideMgmt.dto.PaymentResponse;
import com.rideMgmt.dto.NearbyDriver;
import com.rideMgmt.model.Ride;
import com.rideMgmt.repository.RideRepository;
import com.rideMgmt.client.RoutingServiceClient;
import com.rideMgmt.client.FareServiceClient;
import com.rideMgmt.client.PaymentServiceClient;
import com.rideMgmt.client.CabAvailabilityServiceClient;
import com.rideMgmt.kafka.KafkaProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Ride Service - manages ride creation, updates, and lifecycle
 * Handles both legacy (address strings) and new (coordinates) location formats
 */
@Service
public class RideService {

    private static final Logger logger = LoggerFactory.getLogger(RideService.class);
    private final RideRepository rideRepository;

    @Autowired(required = false)
    private RoutingServiceClient routingServiceClient;

    @Autowired(required = false)
    private FareServiceClient fareServiceClient;

    @Autowired(required = false)
    private PaymentServiceClient paymentServiceClient;

    @Autowired(required = false)
    private CabAvailabilityServiceClient cabAvailabilityServiceClient;

    @Autowired(required = false)
    private KafkaProducerService kafkaProducerService;

    public RideService(RideRepository rideRepository) {
        this.rideRepository = rideRepository;
    }

    /**
     * Create a new ride from request
     * Supports both legacy format (pickup/dropoff as strings) and new format (lat/lon coordinates)
     * After creation, automatically calls routing service to calculate optimal distance
     */
    public Ride createRide(CreateRideRequest req) {
        Ride ride = new Ride();
        
        // User information
        ride.setCustomerId(String.valueOf(req.getUserId()));
        ride.setDriverId(null); // not assigned yet
        
        // Legacy location fields - populate from request or generate from coordinates
        if (req.getPickup() != null && !req.getPickup().isEmpty()) {
            ride.setPickupLocation(req.getPickup());
        } else if (req.getPickupLatitude() != null && req.getPickupLongitude() != null) {
            // Generate location string from coordinates if not provided
            ride.setPickupLocation(String.format("Location(%.4f, %.4f)", 
                req.getPickupLatitude(), req.getPickupLongitude()));
        }
        
        if (req.getDropoff() != null && !req.getDropoff().isEmpty()) {
            ride.setDropLocation(req.getDropoff());
        } else if (req.getDropoffLatitude() != null && req.getDropoffLongitude() != null) {
            // Generate location string from coordinates if not provided
            ride.setDropLocation(String.format("Location(%.4f, %.4f)", 
                req.getDropoffLatitude(), req.getDropoffLongitude()));
        }
        
        // New coordinate-based location fields
        ride.setPickupLatitude(req.getPickupLatitude());
        ride.setPickupLongitude(req.getPickupLongitude());
        ride.setDropoffLatitude(req.getDropoffLatitude());
        ride.setDropoffLongitude(req.getDropoffLongitude());
        
        // Ride preferences
        ride.setRideType(req.getRideType());
        
        // Initial ride state
        ride.setStatus("REQUESTED");
        ride.setFare(req.getFare()); // Use fare from request if provided
        ride.setStartTime(LocalDateTime.now());
        ride.setEndTime(null);
        ride.setDistanceKm(null);

        logger.info("Creating ride for userId: {}", req.getUserId());
        logger.info("Received fare from request: {}", req.getFare());
        logger.info("Ride type: {}", req.getRideType());
        logger.info("Pickup: {}, Dropoff: {}", req.getPickup(), req.getDropoff());
        
        Ride savedRide = rideRepository.save(ride);
        logger.info("Saved ride with ID: {}, Fare: {}", savedRide.getId(), savedRide.getFare());
        
        // Send Kafka event for ride creation
        logger.info("🔍 DEBUG: kafkaProducerService is null? {}", (kafkaProducerService == null));
        if (kafkaProducerService != null) {
            logger.info("🚀 Attempting to send Kafka event for ride: {}", savedRide.getId());
            kafkaProducerService.sendRideCreatedEvent(
                savedRide.getId(),
                req.getUserId(),
                req.getUserEmail() != null ? req.getUserEmail() : "user@example.com",
                savedRide.getPickupLocation(),
                savedRide.getDropLocation(),
                savedRide.getStatus(),
                savedRide.getFare()
            );
        } else {
            logger.error("❌ KafkaProducerService is NULL - Kafka event NOT sent!");
        }
        
        // Call routing service to calculate optimal distance and route
        if (routingServiceClient != null && savedRide.getId() != null) {
            callRoutingServiceForOptimalDistance(savedRide.getId());
        }
        
        return savedRide;
    }
    
    /* Then calls fare service to calculate and populate fare
     */
    private void callRoutingServiceForOptimalDistance(Long rideId) {
        try {
            logger.info("Calling routing service for ride {}", rideId);
            
            RoutingServiceClient.RouteResponse routeResponse = routingServiceClient.calculateOptimalRoute(rideId);
            
            if (routeResponse != null && routeResponse.getTotalDistance() != null) {
                // Update the ride with the optimal distance and route information
                Ride ride = getRideById(rideId);
                if (ride != null) {
                    ride.setRouteId(routeResponse.getRouteId());
                    ride.setDistanceKm(routeResponse.getTotalDistance());
                    ride.setEstimatedDurationSeconds(routeResponse.getEstimatedDuration());
                    rideRepository.save(ride);
                    
                    logger.info("✅ Successfully updated ride {} with optimal distance: {} km", 
                               rideId, routeResponse.getTotalDistance());
                    
                    // Now call fare service to calculate fare
                    callFareServiceForFareCalculation(ride);
                }
            } else {
                logger.warn("Routing service returned no distance data for ride {}", rideId);
            }
        } catch (Exception e) {
            logger.error("Error calling routing service for ride {}: {}", rideId, e.getMessage(), e);
            // Don't fail ride creation if routing service is unavailable
        }
    }

    /**
     * Call fare service to calculate fare for a ride
     * Updates the ride with calculated fare amount
     * Then creates initial payment record
     */
    private void callFareServiceForFareCalculation(Ride ride) {
        try {
            if (fareServiceClient == null || ride.getDistanceKm() == null) {
                logger.warn("Cannot calculate fare - fareServiceClient is null or distance is null");
                return;
            }

            logger.info("Calling fare service for ride {}", ride.getId());
            
            // Call fare service with ride details INCLUDING LOCATIONS
            FareServiceClient.BillResponse billResponse = fareServiceClient.calculateFareWithLocations(
                    String.valueOf(ride.getId()),
                    Long.parseLong(ride.getCustomerId()),
                    ride.getPickupLocation(),
                    ride.getDropLocation(),
                    ride.getDistanceKm(),
                    ride.getEstimatedDurationSeconds()
            );
            
            if (billResponse != null && billResponse.getTotalFare() != null) {
                // Update the ride with the calculated fare
                ride.setFare(billResponse.getTotalFare());
                rideRepository.save(ride);
                
                logger.info("✅ Successfully updated ride {} with calculated fare: ${}", 
                           ride.getId(), billResponse.getTotalFare());
                logger.info("   Base Fare: ${}, Distance Fare: ${}, Time Fare: ${}, Surge: {}x",
                           billResponse.getBaseFare(),
                           billResponse.getDistanceFare(),
                           billResponse.getTimeFare(),
                           billResponse.getSurgeMultiplier());
                
                // Assign available driver after fare calculation (NEW)
                assignAvailableDriver(ride);
                
                // Create initial payment record after driver assignment
                createInitialPaymentRecord(ride);
            } else {
                logger.warn("Fare service returned no fare data for ride {}", ride.getId());
            }
        } catch (Exception e) {
            logger.error("Error calling fare service for ride {}: {}", ride.getId(), e.getMessage(), e);
            // Don't fail ride if fare calculation fails
        }
    }

    /**
     * Assign an available driver to the ride
     * Called after fare calculation but before payment creation
     * Failure to assign driver does NOT fail ride creation
     */
    private void assignAvailableDriver(Ride ride) {
        try {
            if (cabAvailabilityServiceClient == null) {
                logger.warn("CabAvailabilityServiceClient is not available - skipping driver assignment");
                return;
            }
            
            if (ride.getPickupLatitude() == null || ride.getPickupLongitude() == null) {
                logger.warn("Ride {} has no pickup coordinates - skipping driver assignment", ride.getId());
                return;
            }
            
            logger.info("Assigning available driver for ride {}", ride.getId());
            
            // Find nearby drivers within 1500m radius
            List<NearbyDriver> nearbyDrivers = cabAvailabilityServiceClient.findNearbyDrivers(
                    ride.getPickupLatitude(),
                    ride.getPickupLongitude(),
                    1500
            );
            
            if (nearbyDrivers != null && !nearbyDrivers.isEmpty()) {
                // Assign first available driver
                NearbyDriver assignedDriver = nearbyDrivers.get(0);
                ride.setDriverId(assignedDriver.getId());
                rideRepository.save(ride);
                
                logger.info("✅ Driver assigned successfully for ride {}", ride.getId());
                logger.info("   Driver ID: {}", assignedDriver.getId());
                logger.info("   Driver Location: ({}, {})", 
                           assignedDriver.getLatitude(), assignedDriver.getLongitude());
                
                // Send Kafka event for driver assignment
                if (kafkaProducerService != null) {
                    // Generate driver email (in real app, fetch from user service)
                    String driverEmail = "driver" + assignedDriver.getId() + "@example.com";
                    
                    kafkaProducerService.sendDriverAssignedEvent(
                        ride.getId(),
                        Long.parseLong(ride.getCustomerId()),
                        Long.parseLong(assignedDriver.getId()),
                        driverEmail,
                        ride.getPickupLocation(),
                        ride.getDropLocation(),
                        ride.getRideType(),
                        ride.getFare()
                    );
                }
            } else {
                logger.warn("⚠️ No available drivers found for ride {} within 1500m radius", ride.getId());
                logger.warn("   Ride will be created without driver assignment");
            }
            
        } catch (Exception e) {
            // Log error but don't fail ride creation
            logger.error("❌ Failed to assign driver for ride {}: {}", 
                        ride.getId(), e.getMessage());
            logger.error("   Ride creation will continue, driver can be assigned manually later");
        }
    }

    /**
     * Create initial payment record for a ride
     * Called after fare calculation completes
     * Failure to create payment does NOT fail ride creation
     */
    private void createInitialPaymentRecord(Ride ride) {
        try {
            if (paymentServiceClient == null) {
                logger.warn("PaymentServiceClient is not available - skipping payment creation");
                return;
            }
            
            if (ride.getFare() == null || ride.getFare() <= 0) {
                logger.warn("Ride {} has no valid fare - skipping payment creation", ride.getId());
                return;
            }
            
            logger.info("Creating initial payment record for ride {}", ride.getId());
            
            PaymentResponse paymentResponse = paymentServiceClient.createInitialPayment(
                    String.valueOf(ride.getId()),
                    Long.parseLong(ride.getCustomerId()),
                    ride.getFare()
            );
            
            if (paymentResponse != null) {
                logger.info("✅ Payment record created successfully for ride {}", ride.getId());
                logger.info("   Payment ID: {}", paymentResponse.getId());
                logger.info("   Status: {}", paymentResponse.getStatus());
                logger.info("   Amount: ${}", paymentResponse.getAmount());
            }
            
        } catch (Exception e) {
            // Log error but don't fail ride creation
            logger.error("❌ Failed to create payment record for ride {}: {}", 
                        ride.getId(), e.getMessage());
            logger.error("   Ride creation will continue, payment can be created manually later");
        }
    }

    public List<Ride> getAllRides() {
        return rideRepository.findAll();
    }

    public Ride getRideById(Long id) {
        return rideRepository.findById(id).orElse(null);
    }

    /**
     * Fetch rides for a particular user (customerId)
     */
    public List<Ride> getRidesByUserId(Long userId) {
        return rideRepository.findByCustomerId(String.valueOf(userId));
    }

    /**
     * Update ride details
     * Only updates non-null fields to preserve existing data
     */
    public Ride updateRide(Long id, Ride rideDetails) {
        Ride ride = getRideById(id);
        if (ride != null) {
            // Only update if not null
            if (rideDetails.getCustomerId() != null) {
                ride.setCustomerId(rideDetails.getCustomerId());
            }
            if (rideDetails.getDriverId() != null) {
                ride.setDriverId(rideDetails.getDriverId());
            }
            
            // Update location fields only if provided
            if (rideDetails.getPickupLocation() != null) {
                ride.setPickupLocation(rideDetails.getPickupLocation());
            }
            if (rideDetails.getDropLocation() != null) {
                ride.setDropLocation(rideDetails.getDropLocation());
            }
            if (rideDetails.getPickupLatitude() != null) {
                ride.setPickupLatitude(rideDetails.getPickupLatitude());
            }
            if (rideDetails.getPickupLongitude() != null) {
                ride.setPickupLongitude(rideDetails.getPickupLongitude());
            }
            if (rideDetails.getDropoffLatitude() != null) {
                ride.setDropoffLatitude(rideDetails.getDropoffLatitude());
            }
            if (rideDetails.getDropoffLongitude() != null) {
                ride.setDropoffLongitude(rideDetails.getDropoffLongitude());
            }
            
            // Update ride metadata only if provided
            if (rideDetails.getStatus() != null) {
                ride.setStatus(rideDetails.getStatus());
            }
            if (rideDetails.getFare() != null) {
                ride.setFare(rideDetails.getFare());
            }
            if (rideDetails.getStartTime() != null) {
                ride.setStartTime(rideDetails.getStartTime());
            }
            if (rideDetails.getEndTime() != null) {
                ride.setEndTime(rideDetails.getEndTime());
            }
            if (rideDetails.getDistanceKm() != null) {
                ride.setDistanceKm(rideDetails.getDistanceKm());
            }
            
            // Update routing information only if provided
            if (rideDetails.getRouteId() != null) {
                ride.setRouteId(rideDetails.getRouteId());
            }
            if (rideDetails.getEstimatedDurationSeconds() != null) {
                ride.setEstimatedDurationSeconds(rideDetails.getEstimatedDurationSeconds());
            }
            if (rideDetails.getRideType() != null) {
                ride.setRideType(rideDetails.getRideType());
            }
            
            logger.info("Updating ride: {}", id);
            return rideRepository.save(ride);
        }
        return null;
    }

    public void deleteRide(Long id) {
        logger.info("Deleting ride: {}", id);
        rideRepository.deleteById(id);
    }

    /**
     * Update pricing and distance information
     * Called by Routing/Billing Service after route calculation
     */
    public Ride updatePricing(Long id, Double distanceKm, Double fare) {
        Ride ride = getRideById(id);
        if (ride == null) return null;
        if (distanceKm != null) ride.setDistanceKm(distanceKm);
        if (fare != null) ride.setFare(fare);
        logger.info("Updating pricing for ride {}: distance={} km, fare={}", id, distanceKm, fare);
        return rideRepository.save(ride);
    }

    /**
     * Update route information from Routing Service
     * Called after route calculation with route details
     */
    public Ride updateRouteInfo(Long id, String routeId, Long estimatedDurationSeconds, Double distanceKm) {
        Ride ride = getRideById(id);
        if (ride == null) return null;
        ride.setRouteId(routeId);
        ride.setEstimatedDurationSeconds(estimatedDurationSeconds);
        ride.setDistanceKm(distanceKm);
        logger.info("Updating route info for ride {}: routeId={}, duration={} sec, distance={} km", 
                    id, routeId, estimatedDurationSeconds, distanceKm);
        return rideRepository.save(ride);
    }

    /**
     * Update ride status
     * Used for cancelling rides or updating ride lifecycle status
     */
    public Ride updateStatus(Long id, String status) {
        Ride ride = getRideById(id);
        if (ride == null) return null;
        
        String oldStatus = ride.getStatus();
        ride.setStatus(status);
        logger.info("Updating status for ride {}: status={}", id, status);
        Ride updatedRide = rideRepository.save(ride);
        
        // Send Kafka events based on status change
        if (kafkaProducerService != null && ride.getCustomerId() != null) {
            Long userId = Long.parseLong(ride.getCustomerId());
            
            if ("CANCELLED".equalsIgnoreCase(status)) {
                kafkaProducerService.sendRideCancelledEvent(id, userId, "User cancelled ride");
            } else if (!status.equals(oldStatus)) {
                kafkaProducerService.sendRideUpdatedEvent(id, userId, status, "Status changed from " + oldStatus + " to " + status);
            }
        }
        
        return updatedRide;
    }
}
