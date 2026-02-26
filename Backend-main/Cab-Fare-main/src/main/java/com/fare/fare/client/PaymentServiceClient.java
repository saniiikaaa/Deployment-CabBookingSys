package com.fare.fare.client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * Client for integrating with Payment Service
 * Handles payment creation and status checking
 */
@Component
public class PaymentServiceClient {
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Value("${app.payment-service.url:http://localhost:8086}")
    private String paymentServiceUrl;
    
    /**
     * Create a payment for a ride
     * 
     * @param rideId Ride identifier
     * @param userId User identifier
     * @param amount Payment amount
     * @param description Payment description
     * @return PaymentData containing payment response
     */
    public PaymentData createPayment(String rideId, Long userId, Double amount, String description) {
        try {
            String url = paymentServiceUrl + "/payments/create";
            
            PaymentRequest request = new PaymentRequest();
            request.setRideId(rideId);
            request.setUserId(userId);
            request.setAmount(amount);
            request.setCurrency("USD");
            request.setPaymentMethod("CREDIT_CARD");
            request.setDescription(description);
            
            PaymentResponse response = restTemplate.postForObject(url, request, PaymentResponse.class);
            
            if (response != null) {
                PaymentData paymentData = new PaymentData();
                paymentData.setPaymentId(response.getId());
                paymentData.setRideId(response.getRideId());
                paymentData.setUserId(response.getUserId());
                paymentData.setAmount(response.getAmount());
                paymentData.setStatus(response.getStatus());
                paymentData.setStripePaymentIntentId(response.getStripePaymentIntentId());
                return paymentData;
            }
            
            return null;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to create payment: " + e.getMessage(), e);
        }
    }
    
    /**
     * Get payment status by payment ID
     */
    public PaymentData getPaymentStatus(Long paymentId) {
        try {
            String url = paymentServiceUrl + "/payments/" + paymentId;
            PaymentResponse response = restTemplate.getForObject(url, PaymentResponse.class);
            
            if (response != null) {
                PaymentData paymentData = new PaymentData();
                paymentData.setPaymentId(response.getId());
                paymentData.setStatus(response.getStatus());
                paymentData.setAmount(response.getAmount());
                return paymentData;
            }
            
            return null;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to get payment status: " + e.getMessage(), e);
        }
    }

    // DTOs

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentRequest {
        private String rideId;
        private Long userId;
        private Double amount;
        private String currency;
        private String paymentMethod;
        private String description;
        private String stripeTokenId;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentResponse {
        private Long id;
        private String rideId;
        private Long userId;
        private Double amount;
        private String currency;
        private String status;
        private String paymentMethod;
        private String description;
        private String stripePaymentIntentId;
        private String stripeChargeId;
        private String failureReason;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaymentData {
        private Long paymentId;
        private String rideId;
        private Long userId;
        private Double amount;
        private String status;
        private String stripePaymentIntentId;
    }
}
