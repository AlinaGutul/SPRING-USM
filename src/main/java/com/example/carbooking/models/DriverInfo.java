package com.example.carbooking.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Getter
@Setter
@ToString
public class DriverInfo{
    @Id
    private int id;

    @NotNull(message = DRIVER_NOT_NULL)
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "id")
    private User driver;

    @Min(value = 1, message = YEARS_OF_EXPERIENCE_MIN)
    private int yearsOfExperience;

    @NotBlank(message = REGISTRATION_NUMBER_REQUIRED)
    @Column(unique = true, nullable = false)
    private String registrationNumber;

    @NotNull(message = VEHICLE_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false)
    private Vehicle vehicle;

    public DriverInfo(int driverId, User driver, int yearsOfExperience, String registrationNumber, Vehicle vehicle) {
        this.id = driverId;
        this.driver = driver;
        this.yearsOfExperience = yearsOfExperience;
        this.registrationNumber = registrationNumber;
        this.vehicle = vehicle;
    }

    public DriverInfo() {

    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        DriverInfo that = (DriverInfo) o;
        return Objects.equals(registrationNumber, that.registrationNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(registrationNumber);
    }
}