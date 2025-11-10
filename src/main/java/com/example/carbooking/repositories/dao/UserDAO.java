package com.example.carbooking.repositories.dao;

import com.example.carbooking.models.User;
import com.example.carbooking.repositories.UserRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.Optional;

@Repository
public class UserDAO implements UserRepository {
    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, User> resultSetUserMapper;

    @Autowired
    public UserDAO(DatabaseUtils databaseUtils,  Mapper<ResultSet, User> resultSetUserMapper) {
        this.databaseUtils = databaseUtils;
        this.resultSetUserMapper = resultSetUserMapper;
    }

    @Override
    public boolean save(User user) {
        int userTypeId = user.getUserType().getId();

        String query = "INSERT INTO \"user\" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        databaseUtils.execute(query,
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getPassword(),
                userTypeId);
        return true;
    }

    @Override
    public void deleteById(int userId) {
        String query = "DELETE FROM \"user\" WHERE id = ?";
        databaseUtils.execute(query, userId);
    }

    @Override
    public Optional<User> findById(int userId) {
        String query = "SELECT * FROM \"user\" WHERE id = ?";
        return Optional.ofNullable(databaseUtils.findOne(query, resultSetUserMapper, userId));
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String query = "SELECT * FROM \"user\" WHERE email = ?";
        return Optional.ofNullable(databaseUtils.findOne(query, resultSetUserMapper, email));
    }

    @Override
    public void update(User user) {
        String query = """
        UPDATE "user"
        SET first_name = ?, 
            last_name = ?, 
            date_of_birth = ?, 
            email = ?, 
            phone_number = ?, 
            password = ?
        WHERE id = ?
        """;

        databaseUtils.execute(query,
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getPassword(),
                user.getId()
        );
    }
}