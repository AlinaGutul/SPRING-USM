package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.models.Booking;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;

@Component
public class ResultSetBookingMapper implements Mapper<ResultSet, Booking>{
    private final  Mapper<ResultSet, Ride> rideMapper;
    private final  Mapper<ResultSet, User> userMapper;

    @Autowired
    public ResultSetBookingMapper(@Qualifier("resultSetRideMapper") Mapper<ResultSet, Ride> rideMapper,
                                  @Qualifier("resultSetUserMapper") Mapper<ResultSet, User> userMapper) {
        this.rideMapper = rideMapper;
        this.userMapper = userMapper;
    }

    @Override
    public Booking map(ResultSet rs) {
        try {
            Ride ride = rideMapper.map(rs);
            User passenger = userMapper.map(rs);
            Booking booking = new Booking(ride, passenger);
            booking.setId(rs.getInt("booking_id"));
            booking.setBookingStatus(BookingStatus.fromId(rs.getInt("booking_status_id")));

            return booking;
        } catch (Exception e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to Booking");
        }
    }
}
