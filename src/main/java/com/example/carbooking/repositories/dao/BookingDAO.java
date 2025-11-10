package com.example.carbooking.repositories.dao;

import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Booking;
import com.example.carbooking.models.Ride;
import com.example.carbooking.repositories.BookingRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

@Repository
public class BookingDAO implements BookingRepository {
    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, Ride> rideMapper;
    private final Mapper<ResultSet, Booking> bookingMapper;

    @Autowired
    public BookingDAO(DatabaseUtils databaseUtils, Mapper<ResultSet, Ride> rideMapper, Mapper<ResultSet, Booking> bookingMapper) {
        this.databaseUtils = databaseUtils;
        this.rideMapper = rideMapper;
        this.bookingMapper = bookingMapper;
    }

    @Override
    public Optional<Booking> findByRideIdAndPassengerId(int rideId, int passengerId) {
        String query = """
                SELECT booking.id AS booking_id, booking.booking_status_id,
                       ride.id AS ride_id, ride.date_of_the_ride, ride.destination_from, ride.destination_to, 
                       ride.available_seats, ride.ride_status_id, ride.owner_id,
                       "user".id, "user".first_name, "user".last_name, "user".date_of_birth, 
                       "user".email, "user".phone_number, "user".password, "user".user_type_id,
                       owner.id AS owner_id, owner.first_name AS owner_first_name, owner.last_name AS owner_last_name, 
                       owner.email AS owner_email, owner.phone_number AS owner_phone_number,
                       owner.date_of_birth AS owner_date_of_birth,
                       owner.password AS owner_password,
                       owner.user_type_id AS owner_user_type_id
                FROM booking
                JOIN "user" ON booking.passenger_id = "user".id
                JOIN ride ON booking.ride_id = ride.id
                JOIN "user" owner ON ride.owner_id = owner.id
                WHERE booking.ride_id = ? AND booking.passenger_id = ?
                """;
        return Optional.ofNullable(databaseUtils.findOne(query, bookingMapper, rideId, passengerId));
    }

    @Override
    public boolean save(Booking booking) {
        String query = """
                    INSERT INTO booking (booking_status_id, ride_id, passenger_id)
                    VALUES (?, ?, ?)
                    """;
        databaseUtils.execute(query, booking.getBookingStatus().getId(), booking.getRide().getId(), booking.getPassenger().getId());
        return true;
    }

    @Override
    public void deleteById(int bookingId) {
        String query = """
                    DELETE FROM booking
                    WHERE id = ?
                    """;
        databaseUtils.execute(query, bookingId);
    }

    @Override
    public Optional<Booking> findById(int bookingId) {
        String query = """
                SELECT booking.id AS booking_id, booking.booking_status_id,
                       ride.id AS ride_id, ride.date_of_the_ride, ride.destination_from, ride.destination_to, 
                       ride.available_seats, ride.ride_status_id, ride.owner_id,
                       "user".id, "user".first_name, "user".last_name, "user".date_of_birth, 
                       "user".email, "user".phone_number, "user".password, "user".user_type_id,
                       owner.id AS owner_id, owner.first_name AS owner_first_name, owner.last_name AS owner_last_name, 
                       owner.email AS owner_email, owner.phone_number AS owner_phone_number,
                       owner.date_of_birth AS owner_date_of_birth,
                       owner.password AS owner_password,
                       owner.user_type_id AS owner_user_type_id
                FROM booking
                JOIN "user" ON booking.passenger_id = "user".id
                JOIN ride ON booking.ride_id = ride.id
                JOIN "user" owner ON ride.owner_id = owner.id
                    WHERE booking.id = ?
                """;
        return Optional.ofNullable(databaseUtils.findOne(query, bookingMapper, bookingId));
    }

    @Override
    public List<Booking> findByOwnerIdAndbookingStatus(int ownerId, BookingStatus status) {
        String query = """
                SELECT booking.id AS booking_id, booking.booking_status_id,
                       ride.id AS ride_id, ride.date_of_the_ride, ride.destination_from, ride.destination_to, 
                       ride.available_seats, ride.ride_status_id, ride.owner_id,
                       "user".id, "user".first_name, "user".last_name, "user".date_of_birth, 
                       "user".email, "user".phone_number, "user".password, "user".user_type_id,
                       owner.id AS owner_id, owner.first_name AS owner_first_name, owner.last_name AS owner_last_name, 
                       owner.email AS owner_email, owner.phone_number AS owner_phone_number,
                       owner.date_of_birth AS owner_date_of_birth,
                       owner.password AS owner_password,
                       owner.user_type_id AS owner_user_type_id
                FROM booking
                JOIN "user" ON booking.passenger_id = "user".id
                JOIN ride ON booking.ride_id = ride.id
                JOIN "user" owner ON ride.owner_id = owner.id
                WHERE ride.owner_id = ? AND booking.booking_status_id = ?
                """;
        return databaseUtils.findMany(query, bookingMapper, ownerId, status.getId());
    }

    @Override
    public List<Ride> findByBookingStatusAndRideStatusAndPassengerId(BookingStatus bookingStatus, RideStatus rideStatus, int passengerId) {
        String query = """
                SELECT ride.id AS ride_id, ride.date_of_the_ride, ride.destination_from, ride.destination_to, 
                       ride.available_seats, ride.ride_status_id, ride.owner_id,
                       owner.id AS owner_id, owner.first_name AS owner_first_name, owner.last_name AS owner_last_name, 
                       owner.email AS owner_email, owner.phone_number AS owner_phone_number,
                       owner.date_of_birth AS owner_date_of_birth,
                       owner.password AS owner_password,
                       owner.user_type_id AS owner_user_type_id
                FROM booking
                JOIN ride ON booking.ride_id = ride.id
                JOIN "user" owner ON ride.owner_id = owner.id
                WHERE booking.passenger_id = ? AND booking.booking_status_id = ? AND ride.ride_status_id = ?
                """;
        return databaseUtils.findMany(query, rideMapper, passengerId, bookingStatus.getId(), rideStatus.getId());
    }
}