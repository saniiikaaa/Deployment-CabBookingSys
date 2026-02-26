package com.payment.service;

import com.payment.client.RideServiceClient;
import com.payment.dto.ConfirmPaymentRequest;
import com.payment.dto.PaymentRequest;
import com.payment.dto.PaymentResponse;
import com.payment.kafka.KafkaProducerService;
import com.payment.model.Payment;
import com.payment.model.PaymentStatus;
import com.payment.repository.PaymentRepository;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.param.PaymentIntentConfirmParams;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private final KafkaProducerService kafkaProducerService;
    private final RideServiceClient rideServiceClient;
    
    /**
     * Create a new payment and Stripe PaymentIntent
     * Implements idempotency - returns existing payment if one already exists for the ride
     */
    @Transactional
    public PaymentResponse createPayment(PaymentRequest request) {
        log.info("Creating payment for ride: {}, user: {}, amount: {}", 
                request.getRideId(), request.getUserId(), request.getAmount());
        
        // Check if payment already exists for this ride (idempotency)
        Optional<Payment> existingPayment = paymentRepository.findByRideId(request.getRideId());
        if (existingPayment.isPresent()) {
            log.info("Payment already exists for ride: {}, returning existing payment ID: {}", 
                    request.getRideId(), existingPayment.get().getId());
            return mapToResponse(existingPayment.get());
        }
        
        try {
            // Create Stripe PaymentIntent
            Long amountInCents = (long) (request.getAmount() * 100);
            
            PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                    .setAmount(amountInCents)
                    .setCurrency(request.getCurrency().toLowerCase())
                    .setDescription(request.getDescription())
                    .putMetadata("rideId", request.getRideId())
                    .putMetadata("userId", String.valueOf(request.getUserId()))
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .setAllowRedirects(PaymentIntentCreateParams.AutomaticPaymentMethods.AllowRedirects.NEVER)
                                    .build()
                    )
                    .build();
            
            PaymentIntent paymentIntent = PaymentIntent.create(params);
            
            // Save payment to database
            Payment payment = new Payment();
            payment.setRideId(request.getRideId());
            payment.setUserId(request.getUserId());
            payment.setAmount(request.getAmount());
            payment.setCurrency(request.getCurrency());
            payment.setStatus(PaymentStatus.PENDING);
            payment.setPaymentMethod(request.getPaymentMethod());
            payment.setDescription(request.getDescription());
            payment.setStripePaymentIntentId(paymentIntent.getId());
            payment.setStripeClientSecret(paymentIntent.getClientSecret());
            
            Payment savedPayment = paymentRepository.save(payment);
            
            log.info("Payment created successfully with ID: {}, Stripe PaymentIntent: {}", 
                    savedPayment.getId(), paymentIntent.getId());
            
            return mapToResponse(savedPayment);
            
        } catch (StripeException e) {
            log.error("Stripe error while creating payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create payment with Stripe: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error creating payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to create payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Confirm a payment with payment method
     */
    @Transactional
    public PaymentResponse confirmPayment(Long paymentId, ConfirmPaymentRequest request) {
        log.info("Confirming payment: {}", paymentId);
        
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));
        
        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(payment.getStripePaymentIntentId());
            
            PaymentIntentConfirmParams params = PaymentIntentConfirmParams.builder()
                    .setPaymentMethod(request.getPaymentMethodId())
                    .build();
            
            paymentIntent = paymentIntent.confirm(params);
            
            // Update payment status based on PaymentIntent status
            payment.setStatus(mapStripeStatus(paymentIntent.getStatus()));
            
            // Get the latest charge ID if available
            if (paymentIntent.getLatestCharge() != null) {
                payment.setStripeChargeId(paymentIntent.getLatestCharge());
            }
            
            Payment updatedPayment = paymentRepository.save(payment);
            
            log.info("Payment confirmed successfully: {}, Status: {}", paymentId, updatedPayment.getStatus());
            
            // Send Kafka event if payment succeeded
            if (updatedPayment.getStatus() == PaymentStatus.SUCCEEDED) {
                try {
                    // Fetch ride details to get driver ID
                    RideServiceClient.RideResponse ride = rideServiceClient.getRideById(updatedPayment.getRideId());
                    if (ride != null && ride.getDriverId() != null) {
                        kafkaProducerService.sendPaymentCompletedEvent(
                            updatedPayment.getId(),
                            updatedPayment.getRideId(),
                            updatedPayment.getUserId(),
                            ride.getDriverId(),
                            updatedPayment.getAmount(),
                            updatedPayment.getStatus().toString()
                        );
                        log.info("✅ Payment completed event sent for payment: {}", paymentId);
                    } else {
                        log.warn("⚠️ Could not send payment event: Ride or driver not found for rideId: {}", updatedPayment.getRideId());
                    }
                } catch (Exception e) {
                    log.error("❌ Failed to send payment completed event: {}", e.getMessage(), e);
                }
            }
            
            return mapToResponse(updatedPayment);
            
        } catch (StripeException e) {
            log.error("Stripe error while confirming payment: {}", e.getMessage(), e);
            payment.setStatus(PaymentStatus.FAILED);
            payment.setFailureReason(e.getMessage());
            paymentRepository.save(payment);
            throw new RuntimeException("Failed to confirm payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get payment by ID
     */
    public PaymentResponse getPaymentById(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));
        return mapToResponse(payment);
    }
    
    /**
     * Get payment by ride ID
     */
    public PaymentResponse getPaymentByRideId(String rideId) {
        Payment payment = paymentRepository.findByRideId(rideId)
                .orElseThrow(() -> new RuntimeException("Payment not found for ride: " + rideId));
        return mapToResponse(payment);
    }
    
    /**
     * Get all payments for a user
     */
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Update payment status (webhook handler)
     */
    @Transactional
    public PaymentResponse updatePaymentStatus(String paymentIntentId, String status) {
        Payment payment = paymentRepository.findByStripePaymentIntentId(paymentIntentId)
                .orElseThrow(() -> new RuntimeException("Payment not found for PaymentIntent: " + paymentIntentId));
        
        payment.setStatus(mapStripeStatus(status));
        Payment updatedPayment = paymentRepository.save(payment);
        
        log.info("Payment status updated: {}, New status: {}", payment.getId(), updatedPayment.getStatus());
        
        return mapToResponse(updatedPayment);
    }
    
    /**
     * Cancel a payment
     */
    @Transactional
    public PaymentResponse cancelPayment(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new RuntimeException("Payment not found with ID: " + paymentId));
        
        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(payment.getStripePaymentIntentId());
            paymentIntent.cancel();
            
            payment.setStatus(PaymentStatus.CANCELLED);
            Payment updatedPayment = paymentRepository.save(payment);
            
            log.info("Payment cancelled successfully: {}", paymentId);
            
            return mapToResponse(updatedPayment);
            
        } catch (StripeException e) {
            log.error("Stripe error while cancelling payment: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to cancel payment: " + e.getMessage(), e);
        }
    }
    
    // Helper methods
    
    private PaymentStatus mapStripeStatus(String stripeStatus) {
        String status = stripeStatus.toLowerCase();
        
        if (status.equals("succeeded")) {
            return PaymentStatus.SUCCEEDED;
        } else if (status.equals("processing")) {
            return PaymentStatus.PROCESSING;
        } else if (status.equals("requires_payment_method") || 
                   status.equals("requires_confirmation") || 
                   status.equals("requires_action")) {
            return PaymentStatus.PENDING;
        } else if (status.equals("canceled")) {
            return PaymentStatus.CANCELLED;
        } else {
            return PaymentStatus.FAILED;
        }
    }
    
    private PaymentResponse mapToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .rideId(payment.getRideId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .paymentMethod(payment.getPaymentMethod())
                .description(payment.getDescription())
                .stripePaymentIntentId(payment.getStripePaymentIntentId())
                .stripeChargeId(payment.getStripeChargeId())
                .stripeClientSecret(payment.getStripeClientSecret())
                .failureReason(payment.getFailureReason())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }
}
