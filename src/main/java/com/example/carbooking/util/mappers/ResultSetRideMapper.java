package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ResultSetRideMapper implements Mapper<ResultSet, Ride>{
    private final  Mapper<ResultSet, User> ownerUserMapper;

    @Autowired
    public ResultSetRideMapper( @Qualifier("resultSetOwnerUserMapper") Mapper<ResultSet, User> ownerUserMapper) {
        this.ownerUserMapper = ownerUserMapper;
    }

    @Override
    public Ride map(ResultSet rs) {

        try {
            Ride ride = new Ride(
                    rs.getDate("date_of_the_ride").toLocalDate().atStartOfDay(),
                    rs.getString("destination_from"),
                    rs.getString("destination_to"),
                    rs.getInt("available_seats"),
                    ownerUserMapper.map(rs)
            );
            ride.setId(rs.getInt("ride_id"));
            ride.setRideStatus(RideStatus.fromId(rs.getInt("ride_status_id")));
            return ride;
        } catch (SQLException e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to Ride");
        }
    }
}
