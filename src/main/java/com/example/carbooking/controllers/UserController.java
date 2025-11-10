package com.example.carbooking.controllers;

import com.example.carbooking.dto.*;
import com.example.carbooking.services.BookingService;
import com.example.carbooking.services.RideService;
import com.example.carbooking.services.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@RestController
@RequestMapping("/users")
@Validated
public class UserController {
    private final UserService userService;
    private final BookingService bookingService;
    private final RideService rideService;

    @Autowired
    public UserController(UserService userService, BookingService bookingService, RideService rideService) {
        this.userService = userService;
        this.bookingService = bookingService;
        this.rideService = rideService;
    }

    @PostMapping
    public ResponseEntity<UserFullInfoDTO> createUser(@Valid @RequestBody UserFullInfoDTO userFullInfoDTO) {
        UserFullInfoDTO createdUser = userService.createUser(userFullInfoDTO);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId) {
        userService.deleteUser(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{userId}")
    public ResponseEntity<Void> updateUser(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @Valid @RequestBody UserFullInfoDTO userFullInfoDTO) {
        userService.updateUser(userId, userFullInfoDTO);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserById(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId) {
        final UserDTO userDTO = userService.getUserById(userId);
        return new ResponseEntity<>(userDTO, HttpStatus.OK);
    }

    @GetMapping("/info")
    public ResponseEntity<UserDTO> getUserByEmail(
            @RequestParam @Email(message = EMAIL_FORMAT_INVALID) String email) {
        final UserDTO userDTO = userService.getUserByEmail(email);
        return new ResponseEntity<>(userDTO, HttpStatus.OK);
    }

    @PutMapping("/{userId}/type")
    public ResponseEntity<Void> upgradeToDriver(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @Valid @RequestBody DriverInfoDTO driverInfoDTO) {
        userService.upgradeToDriver(userId, driverInfoDTO);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @DeleteMapping("/{userId}/type")
    public ResponseEntity<Void> downgradeToUser(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId) {
        userService.downgradeToUser(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{userId}/booked-rides")
    public ResponseEntity<Page<RideDTO>> getBookedRides(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @RequestParam(required = false) String destinationFrom,
            @RequestParam(required = false) String destinationTo,
            @RequestParam(required = false) @Future LocalDateTime minDate,
            @RequestParam(required = false) @Future LocalDateTime maxDate,
            Pageable pageable) {
        Page<RideDTO> bookedRides = bookingService.getBookedRides(userId, destinationFrom, destinationTo, minDate, maxDate, pageable);
        return new ResponseEntity<>(bookedRides, HttpStatus.OK);
    }

    @GetMapping("/{userId}/pending-rides")
    public ResponseEntity<Page<RideDTO>> getPendingRides(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @RequestParam(required = false) String destinationFrom,
            @RequestParam(required = false) String destinationTo,
            @RequestParam(required = false) @Future LocalDateTime minDate,
            @RequestParam(required = false) @Future LocalDateTime maxDate,
            Pageable pageable) {
        Page<RideDTO> bookedRides = bookingService.getPendingRides(userId, destinationFrom, destinationTo, minDate, maxDate, pageable);
        return new ResponseEntity<>(bookedRides, HttpStatus.OK);
    }

    @GetMapping("/{userId}/created-rides")
    public ResponseEntity<Page<RideDTO>> getCreatedRides(
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @RequestParam(required = false) String destinationFrom,
            @RequestParam(required = false) String destinationTo,
            @RequestParam(required = false) @Future LocalDateTime minDate,
            @RequestParam(required = false) @Future LocalDateTime maxDate,
            Pageable pageable) {
        final Page<RideDTO> createdRides = rideService.getCreatedRides(userId, destinationFrom, destinationTo, minDate, maxDate, pageable);
        return new ResponseEntity<>(createdRides, HttpStatus.OK);
    }
}
