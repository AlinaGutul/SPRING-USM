package com.example.carbooking.controllers;

import com.example.carbooking.dto.RideReviewCreateDTO;
import com.example.carbooking.dto.RideReviewDTO;
import com.example.carbooking.services.RideReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@RestController
@RequestMapping("/reviews")
@Validated
public class RideReviewController {

    private final RideReviewService rideReviewService;

    @Autowired
    public RideReviewController(RideReviewService rideReviewService) {
        this.rideReviewService = rideReviewService;
    }

    @PostMapping
    public ResponseEntity<RideReviewDTO> createRideReview(
            @Valid @RequestBody RideReviewCreateDTO rideReviewDTO) {
        RideReviewDTO createdRideReview = rideReviewService.createReview(rideReviewDTO);
        return new ResponseEntity<>(createdRideReview, HttpStatus.CREATED);
    }

    @GetMapping("/{revieweeId}")
    public ResponseEntity<Page<RideReviewDTO>> getRideReviews(
            @PathVariable @Min(value = 1, message = REVIEWEE_ID_GREATER_THAN_ZERO) int revieweeId,
            @RequestParam(required = false) @Min(value = 0, message = RATING_MIN) @Max(value = 5, message = RATING_MAX) Float minRating,
            @RequestParam(required = false) @Min(value = 0, message = RATING_MIN) @Max(value = 5, message = RATING_MAX) Float maxRating,
            Pageable pageable
    ) {
        final Page<RideReviewDTO> rideReviewDTOList = rideReviewService.getReviewsForReviewee(revieweeId, minRating, maxRating, pageable);
        return new ResponseEntity<>(rideReviewDTOList, HttpStatus.OK);
    }
}
