package com.fare.fare.service;

import com.fare.fare.dto.BillResponse;
import com.fare.fare.dto.FareRequest;
import com.fare.fare.entity.FareEntity;
import com.fare.fare.repository.FareRepository;
import com.fare.fare.client.RoutingServiceClient;
import com.fare.fare.client.PaymentServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Fare Calculation Service
 * Integrates with Routing Service to get optimal distance and duration
 * Then calculates fare based on distance, time, and surge pricing
 */
@Service
@RequiredArgsConstructor
public class FareCalculationService {

    private final FareRepository fareRepository;
    private final RoutingServiceClient routingServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    private static final double BASE_FARE = 50.0; // Flat base price
    private static final double RATE_PER_KM = 12.0; // ₹12 per KM
    private static final double RATE_PER_MINUTE = 2.0; // ₹2 per minute
    private static final double PEAK_SURGE_MULTIPLIER = 1.5;

    /**
     * Calculate fare for a request
     * If coordinates are provided, fetches optimal distance from Routing Service
     * Otherwise uses provided distance and duration
     * AUTOMATICALLY SAVES FARE TO DATABASE
     */
    public BillResponse calculateFare(FareRequest request) {
        double distanceKm;
        double durationMinutes;
        String routeId = null;
        
        // Determine distance and duration source
        if (request.hasCoordinates()) {
            // Fetch from Routing Service
            RoutingServiceClient.RouteData routeData = 
                routingServiceClient.calculateOptimalDistance(
                    request.getRideId(),
                    request.getPickupLatitude(),
                    request.getPickupLongitude(),
                    request.getDropoffLatitude(),
                    request.getDropoffLongitude()
                );
            
            if (routeData != null) {
                distanceKm = routeData.getDistance();
                durationMinutes = routeData.getDurationSeconds() / 60.0;
                routeId = routeData.getRouteId();
            } else {
                // Fallback: If Routing Service fails, throw error
                throw new RuntimeException("Failed to calculate route from Routing Service");
            }
        } else if (request.hasDirectDistance()) {
            // Use provided distance and duration
            distanceKm = request.getDistanceKm();
            durationMinutes = request.getDurationMinutes();
        } else {
            throw new IllegalArgumentException(
                "Request must have either coordinates (for routing integration) or direct distance/duration");
        }

        // Calculate fare components
        double distanceFare = distanceKm * RATE_PER_KM;
        double timeFare = durationMinutes * RATE_PER_MINUTE;
        double surgeMultiplier = request.isPeakHour() ? PEAK_SURGE_MULTIPLIER : 1.0;

        double totalFare = (BASE_FARE + distanceFare + timeFare) * surgeMultiplier;

        // Build response
        BillResponse response = new BillResponse();
        response.setBillId(UUID.randomUUID().toString());
        response.setRideId(request.getRideId());
        response.setRouteId(routeId);
        response.setBaseFare(BASE_FARE);
        response.setDistanceFare(distanceFare);
        response.setTimeFare(timeFare);
        response.setSurgeMultiplier(surgeMultiplier);
        response.setTotalFare(Math.round(totalFare * 100.0) / 100.0);
        response.setDistanceKm(Math.round(distanceKm * 100.0) / 100.0);
        response.setDurationMinutes(Math.round(durationMinutes * 100.0) / 100.0);
        response.setGeneratedAt(LocalDateTime.now());

        response.setReceiptText(generateReceiptText(request, response, distanceKm, durationMinutes));

        // SAVE FARE TO DATABASE (NEW)
        if (request.getRideId() != null) {
            try {
                saveFareToDatabase(request, response, distanceKm, durationMinutes, 
                                  distanceFare, timeFare, surgeMultiplier, totalFare);
                System.out.println("✅ Fare saved to database for ride: " + request.getRideId());
            } catch (Exception e) {
                System.err.println("❌ Failed to save fare to database: " + e.getMessage());
                e.printStackTrace(); // Print full stack trace
                // Don't fail the calculation if database save fails
            }
        } else {
            System.err.println("⚠️ No rideId provided - skipping database save");
        }

        return response;
    }

    /**
     * Save fare to database with complete details
     */
    private void saveFareToDatabase(FareRequest request, BillResponse response,
                                    double distanceKm, double durationMinutes,
                                    double distanceFare, double timeFare,
                                    double surgeMultiplier, double totalFare) {
        FareEntity entity = new FareEntity();
        entity.setRideId(request.getRideId());
        entity.setPickupLocation(request.getPickupLocation());
        entity.setDropLocation(request.getDropLocation());
        entity.setDistanceKm(distanceKm);
        entity.setDurationMinutes(durationMinutes);
        entity.setBaseFare(BASE_FARE);
        entity.setDistanceFare(distanceFare);
        entity.setTimeFare(timeFare);
        entity.setSurgeMultiplier(surgeMultiplier);
        entity.setTotalFare(totalFare);
        fareRepository.save(entity);
    }

    /**
     * Save fare to database
     */
    public FareEntity saveFare(FareRequest request, double totalFare) {
        FareEntity entity = new FareEntity();
        entity.setPickupLocation(request.getPickupLocation());
        entity.setDropLocation(request.getDropLocation());
        entity.setDistanceKm(request.getDistanceKm() != null ? request.getDistanceKm() : 0);
        entity.setDurationMinutes(request.getDurationMinutes() != null ? request.getDurationMinutes() : 0);
        entity.setTotalFare(totalFare);
        return fareRepository.save(entity);
    }

    /**
     * Create payment for a ride after fare calculation
     * Integrates with Payment Service
     */
    public PaymentServiceClient.PaymentData createPaymentForRide(String rideId, Long userId, 
                                                                  BillResponse billResponse) {
        String description = String.format(
            "Payment for Ride %s - Distance: %.2f km, Duration: %.0f mins, Amount: ₹%.2f",
            rideId,
            billResponse.getDistanceKm(),
            billResponse.getDurationMinutes(),
            billResponse.getTotalFare()
        );
        
        try {
            return paymentServiceClient.createPayment(rideId, userId, billResponse.getTotalFare(), description);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create payment: " + e.getMessage(), e);
        }
    }

    /**
     * Generate receipt text with fare details
     */
    private String generateReceiptText(FareRequest request, BillResponse response, 
                                       double distanceKm, double durationMinutes) {
        return String.format(
                "--- CAB FARE RECEIPT ---\n" +
                        "From: %s\n" +
                        "To: %s\n" +
                        "Distance: %.2f KM\n" +
                        "Duration: %.2f Mins\n" +
                        "------------------------\n" +
                        "Base Fare: ₹%.2f\n" +
                        "Distance Fare: ₹%.2f\n" +
                        "Time Fare: ₹%.2f\n" +
                        "Surge Multiplier: x%.1f\n" +
                        "------------------------\n" +
                        "TOTAL FARE: ₹%.2f\n" +
                        "Generated At: %s\n" +
                        "------------------------",
                request.getPickupLocation() != null ? request.getPickupLocation() : "Pickup",
                request.getDropLocation() != null ? request.getDropLocation() : "Dropoff",
                distanceKm,
                durationMinutes,
                response.getBaseFare(),
                response.getDistanceFare(),
                response.getTimeFare(),
                response.getSurgeMultiplier(),
                response.getTotalFare(),
                response.getGeneratedAt().toString());
    }
}
