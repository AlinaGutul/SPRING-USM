package com.example.carbooking.repositories;

import com.example.carbooking.models.DriverInfo;

import java.util.Optional;

public interface DriverInfoRepository {
    boolean save(DriverInfo driverInfo);
    Optional<DriverInfo> findById(int driverInfoId);
    void deleteById(int driverInfoId);
}
