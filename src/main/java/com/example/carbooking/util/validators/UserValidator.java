package com.example.carbooking.util.validators;

import com.example.carbooking.dto.UserFullInfoDTO;

public interface UserValidator {
    void onCreate(UserFullInfoDTO user);
    void onUpdate(UserFullInfoDTO user, int userId);
}
