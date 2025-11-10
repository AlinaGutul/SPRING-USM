package com.example.carbooking.controllers;

import com.example.carbooking.dto.BookingDTO;
import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.RideFullInfoDTO;
import com.example.carbooking.dto.UserPendingInfoDTO;
import com.example.carbooking.services.BookingService;
import com.example.carbooking.services.RideService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/rides")
@Validated
public class RideController {

    private final RideService rideService;
    private final BookingService bookingService;

    @Autowired
    public RideController(RideService rideService, BookingService bookingService) {
        this.rideService = rideService;
        this.bookingService = bookingService;
    }

    @PostMapping
    public ResponseEntity<RideDTO> createRide(
            @RequestParam @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @Valid @RequestBody RideDTO rideDTO) {
        RideDTO createdRide = rideService.createRide(rideDTO, userId);
        return new ResponseEntity<>(createdRide, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<RideDTO>> getAvailableRides(
            @RequestParam @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int userId,
            @RequestParam(required = false) @Min(value = 1, message = AVAILABLE_SEATS_MIN) Integer nrOfSeats,
            @RequestParam(required = false) String destinationFrom,
            @RequestParam(required = false) String destinationTo,
            @RequestParam(required = false) @Future LocalDateTime minDate,
            @RequestParam(required = false) @Future LocalDateTime maxDate,
            Pageable pageable) {
        final Page<RideDTO> availableRides = rideService.getAvailableRides(userId, nrOfSeats, destinationFrom,
                                                                            destinationTo, minDate, maxDate,pageable);
        return new ResponseEntity<>(availableRides, HttpStatus.OK);
    }

    @DeleteMapping("/{rideId}")
    public ResponseEntity<Void> deleteRide(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId) {
        rideService.deleteRide(rideId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{rideId}")
    public ResponseEntity<Void> updateRide(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @Valid @RequestBody RideDTO rideDTO) {
        rideDTO.setId(rideId);
        rideService.updateRide(rideDTO);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PatchMapping("/{rideId}/status")
    public ResponseEntity<Void> updateRideStatus(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @RequestParam @NotBlank(message = STATUS_NOT_BLANK) String status) {
        rideService.updateRideStatus(rideId, status);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{rideId}/info")
    public ResponseEntity<RideFullInfoDTO> getFullRideInfo(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId) {
        final RideFullInfoDTO rideFullInfoDTO = rideService.getFullRideInfo(rideId);
        return new ResponseEntity<>(rideFullInfoDTO, HttpStatus.OK);
    }

    @GetMapping("/{rideId}/pending-passengers")
    public ResponseEntity<Page<UserPendingInfoDTO>> getPendingPassengers(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @RequestParam(required = false) String destinationFrom,
            @RequestParam(required = false) String destinationTo,
            @RequestParam(required = false) @Future LocalDateTime minDate,
            @RequestParam(required = false) @Future LocalDateTime maxDate,
            Pageable pageable) {
        final Page<UserPendingInfoDTO> pendingInfoDTOList = bookingService.getPendingPassengers(rideId, destinationFrom,
                destinationTo, minDate, maxDate,pageable);
        return new ResponseEntity<>(pendingInfoDTOList, HttpStatus.OK);
    }

    @PatchMapping("/{rideId}/pending-passengers/{passengerId}")
    public ResponseEntity<BookingDTO> updateBookingStatus(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int passengerId,
            @RequestParam @NotBlank(message = STATUS_NOT_BLANK) String status) {
        final BookingDTO updatedBooking = bookingService.updateBookingStatus(rideId, passengerId, status);
        return new ResponseEntity<>(updatedBooking, HttpStatus.OK);
    }

    @PostMapping("/{rideId}/bookings")
    public ResponseEntity<BookingDTO> bookRide(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @RequestParam @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int passengerId) {
        final BookingDTO createdBooking = bookingService.bookRide(rideId, passengerId);
        return new ResponseEntity<>(createdBooking, HttpStatus.CREATED);
    }

    @DeleteMapping("/{rideId}/bookings/{passengerId}")
    public ResponseEntity<Void> unsubscribeFromRide(
            @PathVariable @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO) int rideId,
            @PathVariable @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO) int passengerId) {
        bookingService.unsubscribeFromRide(rideId, passengerId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
