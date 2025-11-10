package com.example.carbooking.util.validators;

import com.example.carbooking.dto.DriverInfoDTO;

public interface DriverInfoValidator {
    void onCreate(DriverInfoDTO driverInfo);
    void onUpdate(DriverInfoDTO driverInfo, int userId);
}
