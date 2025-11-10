package com.example.carbooking.repositories;

import com.example.carbooking.models.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleRepository {
    List<String> findAllUniqueVendors();
    List<String> findModelsByVendor(String vendor);
    Optional<Vehicle> findByModelAndVendor(String model, String vendor);
}

