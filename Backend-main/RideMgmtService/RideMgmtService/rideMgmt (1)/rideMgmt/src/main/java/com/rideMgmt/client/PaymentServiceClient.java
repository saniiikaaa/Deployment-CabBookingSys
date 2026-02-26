package com.rideMgmt.client;

import com.rideMgmt.dto.PaymentResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * Payment Service Client - communicates with Payment Service via RestTemplate
 * Creates initial payment records when rides are booked
 */
@Component
public class PaymentServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceClient.class);
    
    private final RestTemplate restTemplate;
    
    @Value("${payment.service.url:http://localhost:8086}")
    private String paymentServiceUrl;
    
    public PaymentServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Create initial payment record for a ride
     * Called after fare calculation completes
     * 
     * @param rideId The ride ID
     * @param userId The user ID (customer)
     * @param amount The payment amount (from fare calculation)
     * @return PaymentResponse with payment details
     */
    public PaymentResponse createInitialPayment(String rideId, Long userId, Double amount) {
        try {
            String url = paymentServiceUrl + "/payments/create";
            
            logger.info("═══════════════════════════════════════════════════════════════");
            logger.info("Creating initial payment record via Payment Service");
            logger.info("URL: {}", url);
            logger.info("Ride ID: {}", rideId);
            logger.info("User ID: {}", userId);
            logger.info("Amount: ${}", amount);
            
            // Build request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("rideId", rideId);
            requestBody.put("userId", userId);
            requestBody.put("amount", amount);
            requestBody.put("currency", "USD");
            requestBody.put("paymentMethod", "CARD");
            requestBody.put("description", "Payment for Ride #" + rideId);
            
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            // Make REST call
            ResponseEntity<PaymentResponse> response = restTemplate.postForEntity(
                    url, 
                    request, 
                    PaymentResponse.class
            );
            
            PaymentResponse paymentResponse = response.getBody();
            
            if (paymentResponse != null) {
                logger.info("✅ Payment record created successfully");
                logger.info("   Payment ID: {}", paymentResponse.getId());
                logger.info("   Status: {}", paymentResponse.getStatus());
                logger.info("   Amount: ${}", paymentResponse.getAmount());
                logger.info("═══════════════════════════════════════════════════════════════\n");
                return paymentResponse;
            } else {
                logger.error("❌ Payment Service returned null response");
                throw new RuntimeException("Payment Service returned null response");
            }
            
        } catch (Exception e) {
            logger.error("❌ Error calling Payment Service: {}", e.getMessage(), e);
            logger.error("═══════════════════════════════════════════════════════════════\n");
            throw new RuntimeException("Failed to create payment record: " + e.getMessage(), e);
        }
    }
}
