package com.user.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class CabBookingServiceClient {

    private final RestTemplate restTemplate;
    private final String cabBookingServiceUrl;

    public CabBookingServiceClient(
            RestTemplate restTemplate,
            @Value("${cab-booking-service.url:http://localhost:8083}") String cabBookingServiceUrl) {
        this.restTemplate = restTemplate;
        this.cabBookingServiceUrl = cabBookingServiceUrl;
    }

    public void syncDriverProfile(Long userId, String carName, String vehicleNumber) {
        try {
            String url = cabBookingServiceUrl + "/cab/driver/profile/sync";
            
            Map<String, Object> request = new HashMap<>();
            request.put("driverId", String.valueOf(userId));
            request.put("carName", carName);
            request.put("vehicleNumber", vehicleNumber);
            request.put("status", "OFFLINE");
            request.put("latitude", 0.0);
            request.put("longitude", 0.0);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to sync driver profile: " + response.getBody());
            }
        } catch (Exception e) {
            // Log error but don't fail the operation
            System.err.println("Error syncing driver profile for user " + userId + ": " + e.getMessage());
            throw new RuntimeException("Failed to sync driver profile", e);
        }
    }
}
