package com.rideMgmt.repository;

import com.rideMgmt.model.Ride;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RideRepository extends JpaRepository<Ride, Long> {

    // customerId is stored as String in Ride entity
    List<Ride> findByCustomerId(String customerId);
}