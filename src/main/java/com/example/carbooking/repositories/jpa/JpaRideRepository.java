package com.example.carbooking.repositories.jpa;

import com.example.carbooking.models.Ride;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface JpaRideRepository extends JpaRepository<Ride, Integer>, JpaSpecificationExecutor<Ride> {

    @EntityGraph(attributePaths = {"owner"}, type = EntityGraph.EntityGraphType.LOAD)
    Optional<Ride> findById(int id);

}