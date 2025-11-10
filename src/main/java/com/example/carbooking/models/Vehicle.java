package com.example.carbooking.models;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = VENDOR_NAME_REQUIRED)
    private String vendor;

    @NotBlank(message = MODEL_NAME_REQUIRED)
    private String model;
}
