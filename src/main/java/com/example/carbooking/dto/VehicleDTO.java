package com.example.carbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class VehicleDTO {
    @Min(value = 1, message = VEHICLE_ID_GREATER_THAN_ZERO)
    private int id;

    @NotBlank(message = VENDOR_NAME_REQUIRED)
    private String vendor;

    @NotBlank(message = MODEL_NAME_REQUIRED)
    private String model;
}
