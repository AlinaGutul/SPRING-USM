package com.example.carbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class DriverInfoDTO {
    @Min(value = 1, message = YEARS_OF_EXPERIENCE_MIN)
    private int yearsOfExperience;

    @NotBlank(message = REGISTRATION_NUMBER_REQUIRED)
    private String registrationNumber;

    @NotNull(message = VEHICLE_NOT_NULL)
    private VehicleDTO vehicleDTO;
}
