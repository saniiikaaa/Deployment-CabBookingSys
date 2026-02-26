package com.fare.fare.repository;

import com.fare.fare.entity.FareEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FareRepository extends JpaRepository<FareEntity, Long> {
}
