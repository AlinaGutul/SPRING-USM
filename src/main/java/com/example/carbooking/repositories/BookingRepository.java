package com.example.carbooking.repositories;

import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Booking;
import com.example.carbooking.models.Ride;

import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    Optional<Booking> findByRideIdAndPassengerId(int rideId, int passengerId);
    boolean save(Booking booking);
    void deleteById(int bookingId);
    Optional<Booking> findById(int bookingId);
    List<Booking> findByOwnerIdAndbookingStatus(int ownerId, BookingStatus status);
    List<Ride> findByBookingStatusAndRideStatusAndPassengerId(BookingStatus bookingStatus, RideStatus rideStatus, int passengerId);
}
