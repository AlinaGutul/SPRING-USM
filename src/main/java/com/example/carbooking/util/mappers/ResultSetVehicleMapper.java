package com.example.carbooking.util.mappers;

import com.example.carbooking.models.Vehicle;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;

@Component
public class ResultSetVehicleMapper implements Mapper<ResultSet, Vehicle>{
    @Override
    public Vehicle map(ResultSet rs) {
        try {
            return new Vehicle(
                    rs.getInt("id"),
                    rs.getString("vendor"),
                    rs.getString("model")
            );
        } catch (Exception e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to Vehicle");
        }
    }
}
