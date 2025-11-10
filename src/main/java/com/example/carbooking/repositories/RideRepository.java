package com.example.carbooking.repositories;

import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Ride;

import java.util.List;
import java.util.Optional;

public interface RideRepository {
    boolean save(Ride ride);
    void deleteByRideId(int rideId);
    Optional<Ride> findById(int rideId);
    List<Ride> findByOwnerId(int ownerId);
    List<Ride> findAvailableRides(int ownerId, RideStatus status);
    void update(Ride ride);
}
