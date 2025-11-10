package com.example.carbooking.repositories;

import com.example.carbooking.models.User;

import java.util.Optional;

public interface UserRepository {
    boolean save(User user);

    void deleteById(int userId);

    Optional<User> findById(int userId);

    Optional<User> findByEmail(String email);
    void update(User user);
}