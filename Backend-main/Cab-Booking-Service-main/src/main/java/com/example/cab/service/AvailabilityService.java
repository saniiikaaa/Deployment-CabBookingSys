package com.example.cab.service;

import com.example.cab.model.DriverProfile;
import com.example.cab.model.DriverProfileSyncRequest;
import com.example.cab.model.DriverStatus;
import com.example.cab.model.NearbyDriver;
import com.example.cab.repository.DriverRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class AvailabilityService {

    private final DriverRepository driverRepository;

    // driverId -> [lat, lng]
    private final Map<String, double[]> locations = new ConcurrentHashMap<>();
    // driverId -> status
    private final Map<String, DriverStatus> statuses = new ConcurrentHashMap<>();

    public AvailabilityService(DriverRepository driverRepository) {
        this.driverRepository = driverRepository;
    }

    /** Upsert or update a driver's latest location. */
    @Transactional
    public void upsertLocation(String driverId, double lat, double lng) {
        // Update in-memory for backward compatibility
        locations.put(driverId, new double[]{lat, lng});
        statuses.putIfAbsent(driverId, DriverStatus.OFFLINE);
        
        // Update database if profile exists
        Optional<DriverProfile> existing = driverRepository.findByDriverId(driverId);
        if (existing.isPresent()) {
            DriverProfile profile = existing.get();
            profile.setLatitude(lat);
            profile.setLongitude(lng);
            driverRepository.save(profile);
        }
    }

    /** Set driver status (AVAILABLE, BUSY, OFFLINE). */
    @Transactional
    public void setStatus(String driverId, DriverStatus status) {
        // Update in-memory for backward compatibility
        statuses.put(driverId, status);
        locations.putIfAbsent(driverId, null);
        
        // Update database if profile exists
        Optional<DriverProfile> existing = driverRepository.findByDriverId(driverId);
        if (existing.isPresent()) {
            DriverProfile profile = existing.get();
            profile.setStatus(status.toString());
            driverRepository.save(profile);
        }
    }

    /** Get available drivers near a point within radius (meters). */
    public List<NearbyDriver> findNearby(double lat, double lng, int radiusMeters) {
        List<NearbyDriver> list = new ArrayList<>();
        
        // Query database for available drivers
        List<DriverProfile> availableDrivers = driverRepository.findByStatus("AVAILABLE");
        
        for (DriverProfile profile : availableDrivers) {
            if (profile.getLatitude() == 0.0 && profile.getLongitude() == 0.0) continue;
            
            if (distanceMeters(lat, lng, profile.getLatitude(), profile.getLongitude()) <= radiusMeters) {
                list.add(new NearbyDriver(
                    profile.getDriverId(),
                    profile.getLatitude(),
                    profile.getLongitude()
                ));
            }
        }
        
        // Fallback to in-memory for backward compatibility
        for (var e : locations.entrySet()) {
            String id = e.getKey();
            
            // Skip if already in database results
            boolean inDb = availableDrivers.stream()
                .anyMatch(p -> p.getDriverId().equals(id));
            if (inDb) continue;

            DriverStatus status = statuses.getOrDefault(id, DriverStatus.OFFLINE);
            if (status != DriverStatus.AVAILABLE) continue;

            double[] coord = e.getValue();
            if (coord == null) continue;

            if (distanceMeters(lat, lng, coord[0], coord[1]) <= radiusMeters) {
                list.add(new NearbyDriver(id, coord[0], coord[1]));
            }
        }
        return list;
    }

    /** Get a minimal driver profile or empty if no location yet. */
    public Optional<DriverProfile> getProfile(String driverId) {
        // Try database first
        Optional<DriverProfile> dbProfile = driverRepository.findByDriverId(driverId);
        if (dbProfile.isPresent()) {
            return dbProfile;
        }
        
        // Fallback to in-memory for backward compatibility
        double[] coord = locations.get(driverId);
        if (coord == null) return Optional.empty();
        DriverStatus status = statuses.getOrDefault(driverId, DriverStatus.OFFLINE);
        return Optional.of(new DriverProfile(driverId, status, coord[0], coord[1]));
    }

    /** Haversine distance (meters). */
    private double distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        final double R = 6371000.0;
        double dA = Math.toRadians(lat2 - lat1);
        double dO = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dA/2) * Math.sin(dA/2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dO/2) * Math.sin(dO/2);
        return R * 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
    }

    /** Sync driver profile from User Service */
    @Transactional
    public void syncDriverProfile(DriverProfileSyncRequest request) {
        if (request.getCarName() == null || request.getCarName().trim().isEmpty()) {
            throw new IllegalArgumentException("Car name is required");
        }
        if (request.getVehicleNumber() == null || request.getVehicleNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle number is required");
        }

        upsertDriverProfile(
            request.getDriverId(),
            request.getCarName(),
            request.getVehicleNumber(),
            request.getLatitude(),
            request.getLongitude(),
            request.getStatus()
        );
    }

    /** Upsert driver profile with complete information */
    @Transactional
    public DriverProfile upsertDriverProfile(String driverId, String carName, String vehicleNumber,
                                            Double latitude, Double longitude, String status) {
        Optional<DriverProfile> existing = driverRepository.findByDriverId(driverId);
        
        DriverProfile profile;
        if (existing.isPresent()) {
            profile = existing.get();
            profile.setCarName(carName);
            profile.setVehicleNumber(vehicleNumber);
            if (latitude != null) profile.setLatitude(latitude);
            if (longitude != null) profile.setLongitude(longitude);
            if (status != null) profile.setStatus(status);
        } else {
            profile = new DriverProfile();
            profile.setDriverId(driverId);
            profile.setCarName(carName);
            profile.setVehicleNumber(vehicleNumber);
            profile.setLatitude(latitude != null ? latitude : 0.0);
            profile.setLongitude(longitude != null ? longitude : 0.0);
            profile.setStatus(status != null ? status : "OFFLINE");
        }
        
        DriverProfile saved = driverRepository.save(profile);
        
        // Update in-memory maps for backward compatibility
        if (saved.getLatitude() != 0.0 || saved.getLongitude() != 0.0) {
            locations.put(driverId, new double[]{saved.getLatitude(), saved.getLongitude()});
        }
        if (saved.getStatus() != null) {
            try {
                statuses.put(driverId, DriverStatus.valueOf(saved.getStatus()));
            } catch (IllegalArgumentException e) {
                statuses.put(driverId, DriverStatus.OFFLINE);
            }
        }
        
        return saved;
    }

    /** Migrate multiple driver profiles */
    @Transactional
    public Map<String, Object> migrateDriverProfiles(List<DriverProfileSyncRequest> requests) {
        int successCount = 0;
        List<String> failedDriverIds = new ArrayList<>();
        
        for (DriverProfileSyncRequest request : requests) {
            try {
                syncDriverProfile(request);
                successCount++;
            } catch (Exception e) {
                failedDriverIds.add(request.getDriverId());
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successCount);
        result.put("failedCount", failedDriverIds.size());
        result.put("failedDriverIds", failedDriverIds);
        return result;
    }
}