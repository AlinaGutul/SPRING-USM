package com.example.carbooking.controllers;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.services.DriverInfoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@RestController()
@RequestMapping("/driver-info")
@Validated
public class DriverInfoController {
    private final DriverInfoService driverInfoService;

    @Autowired
    public DriverInfoController(DriverInfoService driverInfoService) {
        this.driverInfoService = driverInfoService;
    }

    @PostMapping("/{userId}")
    public ResponseEntity<Void> createDriverInfo(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @Valid @RequestBody DriverInfoDTO driverInfoDTO) {
        driverInfoService.createDriverInfo(userId, driverInfoDTO);
        return new ResponseEntity<>(HttpStatus.CREATED);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<DriverInfoDTO> getDriverInfo(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId) {
        final DriverInfoDTO driverInfo = driverInfoService.getDriverInfoById(userId);
        return new ResponseEntity<>(driverInfo, HttpStatus.OK);
    }
}
