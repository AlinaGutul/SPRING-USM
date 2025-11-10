package com.example.carbooking.util.validators;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.example.carbooking.util.constants.ValidationMessages.REGISTRATION_UNIQUE_REQUIRED;

@Component
public class UniqueRegistrationNumberValidator implements DriverInfoValidator {

    private final JpaDriverInfoRepository jpaDriverInfoRepository;

    @Autowired
    public UniqueRegistrationNumberValidator(JpaDriverInfoRepository jpaDriverInfoRepository) {
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
    }

    public void onCreate(DriverInfoDTO driverInfo) {
        validateRegistrationNumber(driverInfo.getRegistrationNumber(), 0);
    }

    public void onUpdate(DriverInfoDTO driverInfo, int userId) {
        validateRegistrationNumber(driverInfo.getRegistrationNumber(), userId);
    }

    private void validateRegistrationNumber(String registrationNumber, int userId) {
        if (registrationNumber == null || registrationNumber.isEmpty()) {
            return;
        }

        jpaDriverInfoRepository.findByRegistrationNumber(registrationNumber).ifPresent(existingUser -> {
            if (userId == 0 || existingUser.getId() != userId) {
                throw new IllegalArgumentException(REGISTRATION_UNIQUE_REQUIRED);
            }
        });
    }
}