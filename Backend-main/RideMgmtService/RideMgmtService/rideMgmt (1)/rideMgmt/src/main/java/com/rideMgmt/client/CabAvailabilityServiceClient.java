package com.rideMgmt.client;

import com.rideMgmt.dto.NearbyDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.List;

/**
 * Cab Availability Service Client - communicates with Cab Availability Service via RestTemplate
 * Finds nearby available drivers for ride assignment
 */
@Component
public class CabAvailabilityServiceClient {
    
    private static final Logger logger = LoggerFactory.getLogger(CabAvailabilityServiceClient.class);
    
    private final RestTemplate restTemplate;
    
    @Value("${cab.availability.service.url:http://localhost:8084}")
    private String cabServiceUrl;
    
    public CabAvailabilityServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    /**
     * Find nearby available drivers within specified radius
     * Called after fare calculation to assign a driver
     * 
     * @param lat Pickup latitude
     * @param lng Pickup longitude
     * @param radius Search radius in meters (default: 1500)
     * @return List of nearby available drivers
     */
    public List<NearbyDriver> findNearbyDrivers(double lat, double lng, int radius) {
        try {
            String url = String.format("%s/cab/availability/nearby?lat=%f&lng=%f&radius=%d", 
                    cabServiceUrl, lat, lng, radius);
            
            logger.info("═══════════════════════════════════════════════════════════════");
            logger.info("Finding nearby drivers via Cab Availability Service");
            logger.info("URL: {}", url);
            logger.info("Pickup Location: ({}, {})", lat, lng);
            logger.info("Search Radius: {}m", radius);
            
            // Make REST call
            ResponseEntity<List<NearbyDriver>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<List<NearbyDriver>>() {}
            );
            
            List<NearbyDriver> nearbyDrivers = response.getBody();
            
            if (nearbyDrivers != null && !nearbyDrivers.isEmpty()) {
                logger.info("✅ Found {} available driver(s)", nearbyDrivers.size());
                for (int i = 0; i < nearbyDrivers.size(); i++) {
                    NearbyDriver driver = nearbyDrivers.get(i);
                    logger.info("   Driver {}: ID={}, Location=({}, {})", 
                            i + 1, driver.getId(), driver.getLatitude(), driver.getLongitude());
                }
                logger.info("═══════════════════════════════════════════════════════════════\n");
                return nearbyDrivers;
            } else {
                logger.warn("⚠️ No available drivers found within {}m radius", radius);
                logger.info("═══════════════════════════════════════════════════════════════\n");
                return Collections.emptyList();
            }
            
        } catch (Exception e) {
            logger.error("❌ Error calling Cab Availability Service: {}", e.getMessage());
            logger.error("   Returning empty list to allow ride creation to continue");
            logger.error("═══════════════════════════════════════════════════════════════\n");
            // Return empty list instead of throwing exception to allow ride creation to continue
            return Collections.emptyList();
        }
    }
}
