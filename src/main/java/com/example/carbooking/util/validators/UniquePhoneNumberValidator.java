package com.example.carbooking.util.validators;

import com.example.carbooking.dto.UserFullInfoDTO;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.example.carbooking.util.constants.ValidationMessages.PHONE_NUMBER_UNIQUE_REQUIRED;

@Component
public class UniquePhoneNumberValidator implements UserValidator {

    private final JpaUserRepository userRepository;

    @Autowired
    public UniquePhoneNumberValidator(JpaUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void onCreate(UserFullInfoDTO user) {
        validatePhoneNumber(user.getPhoneNumber(), 0);
    }

    public void onUpdate(UserFullInfoDTO user, int userId) {
        validatePhoneNumber(user.getPhoneNumber(), userId);
    }

    private void validatePhoneNumber(String phoneNumber, int userId) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            return;
        }

        userRepository.findByPhoneNumber(phoneNumber).ifPresent(existingUser -> {
            if (userId == 0 || existingUser.getId() != userId) {
                throw new IllegalArgumentException(PHONE_NUMBER_UNIQUE_REQUIRED);
            }
        });
    }
}