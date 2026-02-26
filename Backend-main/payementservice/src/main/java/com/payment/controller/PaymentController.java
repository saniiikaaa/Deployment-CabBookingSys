package com.payment.controller;

import com.payment.dto.ConfirmPaymentRequest;
import com.payment.dto.PaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Slf4j
public class PaymentController {
    
    private final PaymentService paymentService;
    
    /**
     * Create a new payment
     * POST /payments/create
     */
    @PostMapping("/create")
    public ResponseEntity<PaymentResponse> createPayment(@Valid @RequestBody PaymentRequest request) {
        log.info("Received payment creation request for ride: {}", request.getRideId());
        try {
            PaymentResponse response = paymentService.createPayment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error creating payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create payment: " + e.getMessage());
        }
    }
    
    /**
     * Create a payment intent (alias for create)
     * POST /payments/create-intent
     */
    @PostMapping("/create-intent")
    public ResponseEntity<PaymentResponse> createPaymentIntent(@Valid @RequestBody PaymentRequest request) {
        log.info("Received payment intent creation request for ride: {}", request.getRideId());
        try {
            PaymentResponse response = paymentService.createPayment(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            log.error("Error creating payment intent: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create payment intent: " + e.getMessage());
        }
    }
    
    /**
     * Confirm a payment with payment method
     * POST /payments/{paymentId}/confirm
     */
    @PostMapping("/{paymentId}/confirm")
    public ResponseEntity<PaymentResponse> confirmPayment(
            @PathVariable Long paymentId,
            @RequestParam(required = false) String tokenId,
            @RequestBody(required = false) ConfirmPaymentRequest request) {
        log.info("Received payment confirmation request for payment: {}", paymentId);
        try {
            // If tokenId is provided as query param, create request object
            if (tokenId != null && request == null) {
                request = new ConfirmPaymentRequest();
                request.setPaymentMethodId(tokenId);
            }
            PaymentResponse response = paymentService.confirmPayment(paymentId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error confirming payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to confirm payment: " + e.getMessage());
        }
    }
    
    /**
     * Confirm a payment with payment method (alternative endpoint)
     * POST /payments/{paymentId}/confirm-with-method
     */
    @PostMapping("/{paymentId}/confirm-with-method")
    public ResponseEntity<PaymentResponse> confirmPaymentWithMethod(
            @PathVariable Long paymentId,
            @RequestParam String paymentMethodId) {
        log.info("Received payment confirmation request for payment: {} with method: {}", paymentId, paymentMethodId);
        try {
            ConfirmPaymentRequest request = new ConfirmPaymentRequest();
            request.setPaymentMethodId(paymentMethodId);
            PaymentResponse response = paymentService.confirmPayment(paymentId, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error confirming payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to confirm payment: " + e.getMessage());
        }
    }
    
    /**
     * Get payment by ID
     * GET /payments/{paymentId}
     */
    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponse> getPaymentById(@PathVariable Long paymentId) {
        log.info("Fetching payment with ID: {}", paymentId);
        try {
            PaymentResponse response = paymentService.getPaymentById(paymentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching payment: {}", e.getMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get payment by ride ID
     * GET /payments/ride/{rideId}
     */
    @GetMapping("/ride/{rideId}")
    public ResponseEntity<PaymentResponse> getPaymentByRideId(@PathVariable String rideId) {
        log.info("Fetching payment for ride: {}", rideId);
        try {
            PaymentResponse response = paymentService.getPaymentByRideId(rideId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error fetching payment for ride: {}", e.getMessage(), e);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Get all payments for a user
     * GET /payments/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByUserId(@PathVariable Long userId) {
        log.info("Fetching payments for user: {}", userId);
        try {
            List<PaymentResponse> responses = paymentService.getPaymentsByUserId(userId);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error fetching payments for user: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to fetch payments: " + e.getMessage());
        }
    }
    
    /**
     * Cancel a payment
     * POST /payments/{paymentId}/cancel
     */
    @PostMapping("/{paymentId}/cancel")
    public ResponseEntity<PaymentResponse> cancelPayment(@PathVariable Long paymentId) {
        log.info("Cancelling payment: {}", paymentId);
        try {
            PaymentResponse response = paymentService.cancelPayment(paymentId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error cancelling payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to cancel payment: " + e.getMessage());
        }
    }
    
    /**
     * Health check endpoint
     * GET /payments/health
     */
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Payment Service is running");
    }
}
