package com.example.carbooking.specifications;

import com.example.carbooking.models.RideReview;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.util.function.BiFunction;

public class RideReviewSpecificationBuilder {

    private Specification<RideReview> spec;

    public RideReviewSpecificationBuilder() {
        this.spec = Specification.where(null);
    }

    public <T> RideReviewSpecificationBuilder apply(BiFunction<RideReviewSpecificationBuilder, T, Specification<RideReview>> function, T value) {
        if (value != null) {
            Specification<RideReview> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and(newSpec);
            }
        }
        return this;
    }

    public <T> RideReviewSpecificationBuilder negate(BiFunction<RideReviewSpecificationBuilder, T, Specification<RideReview>> function, T value) {
        if (value != null) {
            Specification<RideReview> newSpec = function.apply(this, value);
            if (newSpec != null) {
                spec = spec.and((root, query, cb) ->
                        cb.not(newSpec.toPredicate(root, query, cb)));
            }
        }
        return this;
    }

    public Specification<RideReview> withRevieweeId(int revieweeId) {
        return (revieweeId > 0) ? (root, query, cb) -> {
            Join<Object, Object> reviewee = root.join("reviewee", JoinType.INNER);
            return cb.equal(reviewee.get("id"), revieweeId);
        } : null;
    }

    public Specification<RideReview> withRating(float rating) {
        return (rating >= 0 && rating <= 5) ? (root, query, cb) ->
                cb.equal(root.get("rating"), rating) : null;
    }

    public Specification<RideReview> withRatingGreaterThan(float rating) {
        return (rating >= 0) ? (root, query, cb) ->
                cb.greaterThan(root.get("rating"), rating) : null;
    }

    public Specification<RideReview> withRatingLessThan(float rating) {
        return (rating <= 5) ? (root, query, cb) ->
                cb.lessThan(root.get("rating"), rating) : null;
    }

    public Specification<RideReview> build() {
        return spec;
    }
}
