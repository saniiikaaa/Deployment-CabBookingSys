package com.fare.fare.controller;

import com.fare.fare.dto.BillResponse;
import com.fare.fare.dto.FareRequest;
import com.fare.fare.service.FareCalculationService;
import com.fare.fare.client.PaymentServiceClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Fare Service REST Controller
 * Provides endpoints for fare calculation integrated with Routing Service and Payment Service
 */
@RestController
@RequestMapping("/fare")
@RequiredArgsConstructor
public class FareController {

    private final FareCalculationService fareCalculationService;
    private final PaymentServiceClient paymentServiceClient;

    /**
     * Calculate fare estimate
     * Supports two modes:
     * 1. Coordinate-based: Service fetches optimal distance from Routing Service
     * 2. Distance-based: Direct distance and duration provided
     * 
     * POST /api/fare/calculate
     */
    @PostMapping("/calculate")
    public ResponseEntity<?> getFareEstimate(@RequestBody FareRequest request) {
        try {
            BillResponse estimate = fareCalculationService.calculateFare(request);
            return ResponseEntity.ok(estimate);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"Routing Service unavailable: " + e.getMessage() + "\"}");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * Finalize bill for a completed ride and create payment
     * Integrates with both Routing and Payment Services
     * POST /api/fare/bill
     */
    @PostMapping("/bill")
    public ResponseEntity<?> finalizeBill(@RequestBody FareRequest request) {
        try {
            BillResponse bill = fareCalculationService.calculateFare(request);
            fareCalculationService.saveFare(request, bill.getTotalFare());
            
            // Try to create payment in Payment Service (optional - don't fail if this fails)
            if (request.getUserId() != null) {
                try {
                    PaymentServiceClient.PaymentData payment = 
                        fareCalculationService.createPaymentForRide(request.getRideId(), request.getUserId(), bill);
                    
                    // Add payment information to response
                    bill.setPaymentId(payment.getPaymentId());
                    bill.setPaymentStatus(payment.getStatus());
                    bill.setStripePaymentIntentId(payment.getStripePaymentIntentId());
                } catch (Exception paymentError) {
                    // Log the error but don't fail the bill generation
                    System.err.println("Warning: Failed to create payment, but bill was generated successfully: " + paymentError.getMessage());
                    // Set payment fields to null/default values
                    bill.setPaymentId(null);
                    bill.setPaymentStatus("PENDING");
                    bill.setStripePaymentIntentId(null);
                }
            }
            
            return ResponseEntity.ok(bill);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    /**
     * Health check endpoint
     * GET /api/fare/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Fare Service is healthy and integrated with Routing and Payment Services");
    }
}
