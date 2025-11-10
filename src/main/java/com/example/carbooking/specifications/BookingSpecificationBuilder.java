package com.example.carbooking.specifications;

import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Booking;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.function.BiFunction;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

public class BookingSpecificationBuilder {

    private Specification<Booking> spec;

    public BookingSpecificationBuilder() {
        this.spec = Specification.where(null);
    }

    public <T> BookingSpecificationBuilder apply(BiFunction<BookingSpecificationBuilder, T, Specification<Booking>> function, T value) {
        if (value != null) {
            Specification<Booking> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and(newSpec);
            }
        }
        return this;
    }

    public <T> BookingSpecificationBuilder negate(BiFunction<BookingSpecificationBuilder, T, Specification<Booking>> function, T value) {
        if (value != null) {
            Specification<Booking> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and((root, query, cb) ->
                        cb.not(newSpec.toPredicate(root, query, cb)));
            }
        }
        return this;
    }

    public Specification<Booking> withPassengerId(int passengerId) {
        return (passengerId > 0) ? (root, query, cb) -> {
            Join<Object, Object> passenger = root.join("passenger", JoinType.INNER);
            return cb.equal(passenger.get("id"), passengerId);
        } : null;
    }

    public Specification<Booking> withRideId(int rideId) {
        return (rideId > 0) ? (root, query, cb) -> {
            Join<Object, Object> passenger = root.join("ride", JoinType.INNER);
            return cb.equal(passenger.get("id"), rideId);
        } : null;
    }

    public Specification<Booking> withBookingStatus(BookingStatus bookingStatus) {
        return (bookingStatus != null) ? (root, query, cb) ->
                cb.equal(root.get("bookingStatus"), bookingStatus) : null;
    }

    public Specification<Booking> withRideStatus(RideStatus rideStatus) {
        return (rideStatus != null) ? (root, query, cb) -> {
            Join<Object, Object> ride = root.join("ride", JoinType.INNER);
            return cb.equal(ride.get("rideStatus"), rideStatus);
        } : null;
    }

    public Specification<Booking> withDestinationFrom(String destinationFrom) {
        return (destinationFrom != null && !destinationFrom.isEmpty()) ?
                (root, query, cb) -> {
            Join<Object, Object> ride = root.join("ride", JoinType.INNER);
            return cb.equal(ride.get("destinationFrom"), destinationFrom);
        } : null;
    }

    public Specification<Booking> withDestinationTo(String destinationTo) {
        return (destinationTo != null && !destinationTo.isEmpty()) ?
                (root, query, cb) -> {
            Join<Object, Object> ride = root.join("ride", JoinType.INNER);
            return cb.equal(ride.get("destinationTo"), destinationTo);
        } : null;
    }

    public Specification<Booking> withDateAfter(LocalDateTime minDate) {
        return (minDate != null) ? (root, query, cb) -> {
            Join<Object, Object> ride = root.join("ride", JoinType.INNER);
            return cb.greaterThanOrEqualTo(ride.get("dateOfTheRide"), minDate);
        } : null;
    }

    public Specification<Booking> withDateBefore(LocalDateTime maxDate) {
        return (maxDate != null) ? (root, query, cb) -> {
            Join<Object, Object> ride = root.join("ride", JoinType.INNER);
            return cb.lessThanOrEqualTo(ride.get("dateOfTheRide"), maxDate);
        } : null;
    }

    public Specification<Booking> build() {
        return spec;
    }
}
