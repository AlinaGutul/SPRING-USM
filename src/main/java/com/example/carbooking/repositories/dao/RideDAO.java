package com.example.carbooking.repositories.dao;

import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Ride;
import com.example.carbooking.repositories.RideRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

@Repository
public class RideDAO implements RideRepository {

    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, Ride> rideMapper;

    @Autowired
    public RideDAO(DatabaseUtils databaseUtils,  Mapper<ResultSet, Ride> rideMapper) {
        this.databaseUtils = databaseUtils;
        this.rideMapper = rideMapper;
    }

    @Override
    public boolean save(Ride ride) {
        String query = """
            INSERT INTO ride (date_of_the_ride, destination_from, destination_to, available_seats, owner_id, ride_status_id)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        databaseUtils.execute(query,
                ride.getDateOfTheRide(),
                ride.getDestinationFrom(),
                ride.getDestinationTo(),
                ride.getAvailableSeats(),
                ride.getOwner().getId(),
                ride.getRideStatus().getId()
        );
        return true;
    }

    @Override
    public void deleteByRideId(int rideId) {
        String query = "DELETE FROM ride WHERE id = ?";
        databaseUtils.execute(query, rideId);
    }

    @Override
    public Optional<Ride> findById(int rideId) {
        String query = """
            SELECT r.id AS ride_id, r.date_of_the_ride, r.destination_from, r.destination_to, 
                   r.available_seats, r.ride_status_id,
                   u.id AS owner_id, u.first_name AS owner_first_name, u.last_name AS owner_last_name, 
                   u.email AS owner_email, u.phone_number AS owner_phone_number,
                   u.date_of_birth AS owner_date_of_birth,
                   u.password AS owner_password,
                   u.user_type_id AS owner_user_type_id
            FROM ride r
            JOIN "user" u ON r.owner_id = u.id
            WHERE r.id = ?
            """;

        return Optional.ofNullable(databaseUtils.findOne(query, rideMapper, rideId));
    }

    @Override
    public List<Ride> findByOwnerId(int ownerId) {
        String query = """
            SELECT r.id AS ride_id, r.date_of_the_ride, r.destination_from, r.destination_to, 
                   r.available_seats, r.ride_status_id,
                   u.id AS owner_id, u.first_name AS owner_first_name, u.last_name AS owner_last_name, 
                   u.email AS owner_email, u.phone_number AS owner_phone_number,
                   u.date_of_birth AS owner_date_of_birth,
                   u.password AS owner_password,
                   u.user_type_id AS owner_user_type_id
            FROM ride r
            JOIN "user" u ON r.owner_id = u.id
            WHERE u.id = ?
            """;

        return databaseUtils.findMany(query, rideMapper, ownerId);
    }

    @Override
    public List<Ride> findAvailableRides(int ownerId, RideStatus status) {
        String query = """
                SELECT r.id AS ride_id, r.date_of_the_ride, r.destination_from, r.destination_to, 
                       r.available_seats, r.ride_status_id,
                       u.id AS owner_id, u.first_name AS owner_first_name, u.last_name AS owner_last_name, 
                       u.email AS owner_email, u.phone_number AS owner_phone_number,
                       u.date_of_birth AS owner_date_of_birth,
                       u.password AS owner_password,
                       u.user_type_id AS owner_user_type_id
                FROM ride r
                JOIN "user" u ON r.owner_id = u.id
                WHERE u.id != ? AND r.ride_status_id = ? AND r.available_seats > 0
                """;

        return databaseUtils.findMany(query, rideMapper, ownerId, status.getId());
    }

    @Override
    public void update(Ride ride) {
        String query = """
        UPDATE ride
        SET date_of_the_ride = ?, 
            destination_from = ?, 
            destination_to = ?, 
            available_seats = ?, 
            ride_status_id = ?
        WHERE id = ?
        """;

        databaseUtils.execute(query,
                ride.getDateOfTheRide(),
                ride.getDestinationFrom(),
                ride.getDestinationTo(),
                ride.getAvailableSeats(),
                ride.getRideStatus().getId(),
                ride.getId()
        );
    }
}