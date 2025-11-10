package com.example.carbooking.repositories.jpa;

import com.example.carbooking.models.Booking;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface JpaBookingRepository extends JpaRepository<Booking, Integer>, JpaSpecificationExecutor<Booking> {
    @EntityGraph(attributePaths = {"ride"})
    Optional<Booking> findByRideIdAndPassengerId(int rideId, int passengerId);

    @EntityGraph(attributePaths = {"ride", "passenger"})
    Page<Booking> findAll(Specification<Booking> spec, Pageable pageable);
}