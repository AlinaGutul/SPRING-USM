package com.example.carbooking.repositories.dao;

import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.repositories.DriverInfoRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.Optional;

@Repository
public class DriverInfoDAO implements DriverInfoRepository {

    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, DriverInfo> driverInfoMapper;

    @Autowired
    public DriverInfoDAO(DatabaseUtils databaseUtils,  Mapper<ResultSet, DriverInfo> driverInfoMapper) {
        this.databaseUtils = databaseUtils;
        this.driverInfoMapper = driverInfoMapper;
    }

    @Override
    public boolean save(DriverInfo driverInfo) {
        String query = """
            INSERT INTO driver_info (id, years_of_experience, registration_number, vehicle_id) 
            VALUES (?, ?, ?, ?)
            """;

        databaseUtils.execute(query,
                driverInfo.getDriver().getId(),
                driverInfo.getYearsOfExperience(),
                driverInfo.getRegistrationNumber(),
                driverInfo.getVehicle().getId()
        );

        return true;
    }

    @Override
    public Optional<DriverInfo> findById(int driverInfoId) {
        String query = """
            SELECT di.id AS driver_info_id, di.years_of_experience, di.registration_number,
                   v.id , v.vendor, v.model,
                   u.id AS user_id, u.first_name, u.last_name, u.date_of_birth, 
                   u.email, u.phone_number, u.user_type_id, u.password
            FROM driver_info di
            JOIN "user" u ON di.id = u.id
            LEFT JOIN vehicle v ON di.vehicle_id = v.id
            WHERE di.id = ?
            """;

        return Optional.ofNullable(databaseUtils.findOne(query, driverInfoMapper, driverInfoId));
    }

    @Override
    public void deleteById(int driverInfoId) {
        String query = "DELETE FROM driver_info WHERE id = ?";
        databaseUtils.execute(query, driverInfoId);
    }
}