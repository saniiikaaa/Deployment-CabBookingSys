package com.payment.client;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class RideServiceClient {

    @Value("${ride.service.url:http://localhost:8083}")
    private String rideServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public RideResponse getRideById(String rideId) {
        try {
            String url = rideServiceUrl + "/rides/" + rideId;
            log.info("Fetching ride details from: {}", url);
            return restTemplate.getForObject(url, RideResponse.class);
        } catch (Exception e) {
            log.error("Failed to fetch ride details for rideId: {}", rideId, e);
            return null;
        }
    }

    @Data
    public static class RideResponse {
        private Long id;
        private String customerId;
        private String driverId;
        private String status;
        private Double fare;
        private String pickupLocation;
        private String dropLocation;
    }
}
