package com.rideMgmt.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * Configuration for REST clients
 * Provides RestTemplate bean for service-to-service communication
 */
@Configuration
public class RestClientConfig {

    /**
     * Create RestTemplate bean for HTTP communication with other services
     * Used by:
     * - RoutingServiceClient (to calculate routes)
     * - FareServiceClient (to calculate fares)
     * - PaymentServiceClient (to create payments)
     * - CabAvailabilityServiceClient (to find nearby drivers)
     */
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
