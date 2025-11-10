package com.example.carbooking.repositories.jpa;

import com.example.carbooking.models.RideReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface JpaRideReviewRepository extends JpaRepository<RideReview, Integer>, JpaSpecificationExecutor<RideReview> {
    @EntityGraph(attributePaths = {"reviewer", "reviewee"}, type = EntityGraph.EntityGraphType.LOAD)
    Page<RideReview> findAll(Specification<RideReview> spec, Pageable pageable);
}