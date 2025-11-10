package com.example.carbooking.repositories.jpa;

import com.example.carbooking.models.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaVehicleRepository extends JpaRepository<Vehicle, Integer>, JpaSpecificationExecutor<Vehicle> {

    @Query("SELECT DISTINCT v.vendor FROM Vehicle v")
    Page<String> findAllUniqueVendors(Pageable pageable);

    Optional<Vehicle> findByModelAndVendor(String model, String vendor);
}