package com.example.carbooking.repositories.dao;

import com.example.carbooking.models.Vehicle;
import com.example.carbooking.repositories.VehicleRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;
import java.util.Optional;

@Repository
public class VehicleDAO implements VehicleRepository {
    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, Vehicle> resultSetVehicleMapper;

    @Autowired
    public VehicleDAO(DatabaseUtils databaseUtils, Mapper<ResultSet, Vehicle> resultSetVehicleMapper) {
        this.databaseUtils = databaseUtils;
        this.resultSetVehicleMapper = resultSetVehicleMapper;
    }

    @Override
    public List<String> findAllUniqueVendors() {
        String query = "SELECT DISTINCT vendor FROM vehicle";
        return databaseUtils.findMany(query, rs -> {
            try {
                return rs.getString("vendor");
            } catch (Exception e) {
                throw new ActionNotAllowedException("Error mapping ResultSet to vendor");
            }
        });
    }

    @Override
    public List<String> findModelsByVendor(String vendor) {
        String query = "SELECT model FROM vehicle WHERE vendor = ?";
        return databaseUtils.findMany(query, rs -> {
            try {
                return rs.getString("model");
            } catch (Exception e) {
                throw new ActionNotAllowedException("Error mapping ResultSet to model");
            }
        }, vendor);
    }

    @Override
    public Optional<Vehicle> findByModelAndVendor(String model, String vendor) {
        String query = "SELECT id, vendor, model FROM vehicle WHERE model = ? AND vendor = ?";
        return Optional.ofNullable(databaseUtils.findOne(query, resultSetVehicleMapper, model, vendor));
    }
}