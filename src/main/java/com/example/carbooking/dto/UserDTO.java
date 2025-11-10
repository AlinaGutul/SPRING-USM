package com.example.carbooking.dto;

import com.example.carbooking.util.annotations.PhoneNumber;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import lombok.*;

import java.time.LocalDate;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO)
    private String id;

    @NotBlank(message = FIRST_NAME_REQUIRED)
    private String firstName;

    @NotBlank(message = LAST_NAME_REQUIRED)
    private String lastName;

    @Past(message = DATE_OF_BIRTH_PAST)
    private LocalDate dateOfBirth;

    @Email(message = EMAIL_FORMAT_INVALID)
    private String email;

    @PhoneNumber
    private String phoneNumber;
}
