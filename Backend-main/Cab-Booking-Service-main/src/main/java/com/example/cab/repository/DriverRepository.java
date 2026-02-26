package com.example.cab.repository;

import com.example.cab.model.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DriverRepository extends JpaRepository<DriverProfile, Long> {
    Optional<DriverProfile> findByDriverId(String driverId);
    List<DriverProfile> findByStatus(String status);
}
