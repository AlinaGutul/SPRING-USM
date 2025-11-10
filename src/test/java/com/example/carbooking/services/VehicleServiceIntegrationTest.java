package com.example.carbooking.services;

import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.jdbc.Sql;

import java.util.List;

import static com.example.carbooking.util.constants.ErrorMessages.VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Sql(scripts = "/scripts/populate_vehicle.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class VehicleServiceIntegrationTest {

    private final VehicleService vehicleService;
    private final String vendor = "Toyota";

    @Autowired
    VehicleServiceIntegrationTest(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @Test
    void getAllUniqueVendors_shouldReturnListOfUniqueVendors() {
        final List<String> vendors = List.of("Toyota", "Honda");
        Pageable page = PageRequest.of(0, 2);

        final Page<String> result = vehicleService.getAllUniqueVendors(page);

        assertThat(result).containsAll(vendors);
    }

    @Test
    void getAllModelsForVendors_whenVendorExists_shouldReturnListOfModels() {
        final List<String> models = List.of("Corolla", "Camry");
        Pageable page = PageRequest.of(0, 2);

        final Page<String> result = vehicleService.getAllModelsForVendors(vendor, page);

        assertThat(result).containsAll(models);
    }

    @Test
    void getAllModelsForVendors_whenVendorDoesNotExist_shouldReturnEmptyList() {
        final String unknownVendor = "UnknownBrand";
        Pageable page = PageRequest.of(0, 2);

        final Page<String> result = vehicleService.getAllModelsForVendors(unknownVendor, page);

        assertThat(result).isEmpty();
    }

    @Test
    void findMatchingVehicle_whenVehicleExists_shouldReturnVehicle() {
        final String model = "Corolla";
        final VehicleDTO result = vehicleService.findMatchingVehicle(model, vendor);

        assertThat(result.getModel()).isEqualTo(model);
        assertThat(result.getVendor()).isEqualTo(vendor);
    }

    @Test
    void findMatchingVehicle_whenVehicleDoesNotExist_shouldThrowEntityNotFoundException() {
        final String unknownModel = "ModelX";
        final String unknownVendor = "UnknownBrand";
        assertThatThrownBy(() -> vehicleService.findMatchingVehicle(unknownModel, unknownVendor))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR, unknownModel, unknownVendor));
    }
}