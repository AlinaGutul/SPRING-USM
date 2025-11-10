package com.example.carbooking.specifications;

import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Ride;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.function.BiFunction;

public class RideSpecificationBuilder {

    private Specification<Ride> spec;

    public RideSpecificationBuilder() {
        this.spec = Specification.where(null);
    }

    public <T> RideSpecificationBuilder apply(BiFunction<RideSpecificationBuilder, T, Specification<Ride>> function, T value) {
        if (value != null) {
            Specification<Ride> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and(newSpec);
            }
        }
        return this;
    }

    public <T> RideSpecificationBuilder negate(BiFunction<RideSpecificationBuilder, T, Specification<Ride>> function, T value) {
        if (value != null) {
            Specification<Ride> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and((root, query, cb) ->
                        cb.not(newSpec.toPredicate(root, query, cb)));
            }
        }
        return this;
    }

    public Specification<Ride> withOwnerId(int ownerId) {
        return (ownerId > 0) ? (root, query, cb) -> {
            Join<Object, Object> owner = root.join("owner", JoinType.INNER);
            return cb.equal(owner.get("id"), ownerId);
        } : null;
    }

    public Specification<Ride> withRideStatus(RideStatus rideStatus) {
        return (rideStatus != null) ? (root, query, cb) ->
                cb.equal(root.get("rideStatus"), rideStatus) : null;
    }

    public Specification<Ride> withNrOfSeats(Integer nrOfSeats) {
        return (nrOfSeats != null) ? (root, query, cb) ->
                cb.equal(root.get("availableSeats"), nrOfSeats) : null;
    }

    public Specification<Ride> withNrOfSeatsGreaterThan(Integer nrOfSeats) {
        return (nrOfSeats != null) ? (root, query, cb) ->
                cb.greaterThan(root.get("availableSeats"), nrOfSeats) : null;
    }

    public Specification<Ride> withDestinationFrom(String destinationFrom) {
        return (destinationFrom != null && !destinationFrom.isEmpty()) ?
                (root, query, cb) ->
                        cb.equal(root.get("destinationFrom"), destinationFrom) : null;
    }

    public Specification<Ride> withDestinationTo(String destinationTo) {
        return (destinationTo != null && !destinationTo.isEmpty()) ?
                (root, query, cb) ->
                        cb.equal(root.get("destinationTo"), destinationTo) : null;
    }

    public Specification<Ride> withDateAfter(LocalDateTime minDate) {
        return (minDate != null) ?
                (root, query, cb) ->
                        cb.greaterThanOrEqualTo(root.get("dateOfTheRide"), minDate) : null;
    }

    public Specification<Ride> withDateBefore(LocalDateTime maxDate) {
        return (maxDate != null) ?
                (root, query, cb) ->
                        cb.lessThanOrEqualTo(root.get("dateOfTheRide"), maxDate) : null;
    }

    public Specification<Ride> build() {
        return spec;
    }
}
