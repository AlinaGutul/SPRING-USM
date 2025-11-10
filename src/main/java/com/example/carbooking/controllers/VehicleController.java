package com.example.carbooking.controllers;

import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.services.VehicleService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@RestController
@RequestMapping("/vehicles")
@Validated
public class VehicleController {

    private final VehicleService vehicleService;

    @Autowired
    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping("/vendors")
    public ResponseEntity<Page<String>> getAllUniqueVendors(Pageable pageable) {
        Page<String> vendors = vehicleService.getAllUniqueVendors(pageable);
        return new ResponseEntity<>(vendors, HttpStatus.OK);
    }

    @GetMapping("/{vendor}/models")
    public ResponseEntity<Page<String>> getAllModelsForVendor(
            @PathVariable @NotBlank(message = VENDOR_NAME_REQUIRED) String vendor,
            Pageable pageable) {
        Page<String> models = vehicleService.getAllModelsForVendors(vendor, pageable);
        return new ResponseEntity<>(models, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<VehicleDTO> findMatchingVehicle(
            @RequestParam @NotBlank(message = MODEL_NAME_REQUIRED) String model,
            @RequestParam @NotBlank(message = VENDOR_NAME_REQUIRED) String vendor) {
        VehicleDTO vehicle = vehicleService.findMatchingVehicle(model, vendor);
        return new ResponseEntity<>(vehicle, HttpStatus.OK);
    }
}
