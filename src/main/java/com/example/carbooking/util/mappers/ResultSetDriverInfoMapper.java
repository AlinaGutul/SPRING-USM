package com.example.carbooking.util.mappers;

import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.User;
import com.example.carbooking.models.Vehicle;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;

@Component
public class ResultSetDriverInfoMapper implements Mapper<ResultSet, DriverInfo>{
    private final  Mapper<ResultSet, Vehicle> vehicleMapper;
    private final  Mapper<ResultSet, User> userMapper;

    @Autowired
    public ResultSetDriverInfoMapper(@Qualifier("resultSetVehicleMapper") Mapper<ResultSet, Vehicle> vehicleMapper,
                                     @Qualifier("resultSetUserMapper") Mapper<ResultSet, User> userMapper) {
        this.vehicleMapper = vehicleMapper;
        this.userMapper = userMapper;
    }

    @Override
    public DriverInfo map(ResultSet rs) {
        try {
            return new DriverInfo(
                    rs.getInt("driver_info_id"),
                    userMapper.map(rs),
                    rs.getInt("years_of_experience"),
                    rs.getString("registration_number"),
                    vehicleMapper.map(rs)
            );
        } catch (Exception e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to DriverInfo");
        }
    }
}