package com.example.carbooking.repositories;

import com.example.carbooking.models.RideReview;

import java.util.List;

public interface RideReviewRepository {
    boolean save(RideReview rideReview);
    List<RideReview> findByRevieweeId(int revieweeId);
}
