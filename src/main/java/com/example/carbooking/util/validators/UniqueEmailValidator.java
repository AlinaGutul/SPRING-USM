package com.example.carbooking.util.validators;

import com.example.carbooking.dto.UserFullInfoDTO;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import static com.example.carbooking.util.constants.ValidationMessages.EMAIL_UNIQUE_REQUIRED;

@Component
public class UniqueEmailValidator implements UserValidator {

    private final JpaUserRepository userRepository;

    @Autowired
    public UniqueEmailValidator(JpaUserRepository userRepository) {
        this.userRepository = userRepository;
    }
    public void onCreate(UserFullInfoDTO user) {
        validateEmail(user.getEmail(), 0);
    }

    public void onUpdate(UserFullInfoDTO user, int userId) {
        validateEmail(user.getEmail(), userId);
    }

    private void validateEmail(String email, int userId) {
        if (email == null || email.isEmpty()) {
            return;
        }

        userRepository.findByEmail(email).ifPresent(existingUser -> {
            if (userId == 0 || existingUser.getId() != userId) {
                throw new IllegalArgumentException(EMAIL_UNIQUE_REQUIRED);
            }
        });
    }
}