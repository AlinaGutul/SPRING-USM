package com.example.carbooking.repositories.jpa;

import com.example.carbooking.models.DriverInfo;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaDriverInfoRepository extends JpaRepository<DriverInfo, Integer> {
    @EntityGraph(attributePaths = {"vehicle"}, type = EntityGraph.EntityGraphType.LOAD)
    Optional<DriverInfo> findById(int driverInfoId);
    Optional<DriverInfo> findByRegistrationNumber(String registrationNumber);
}