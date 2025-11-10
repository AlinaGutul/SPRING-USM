package com.example.carbooking.models;

import com.example.carbooking.enums.UserType;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.annotations.Password;
import com.example.carbooking.util.annotations.PhoneNumber;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Objects;

import static com.example.carbooking.util.constants.ErrorMessages.DRIVER_CANNOT_CHANGE_TO_DRIVER;
import static com.example.carbooking.util.constants.ErrorMessages.USER_CANNOT_CHANGE_TO_USER;
import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Table(name = "\"user\"")
@Getter
@Setter
@ToString
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = FIRST_NAME_REQUIRED)
    private String firstName;

    @NotBlank(message = LAST_NAME_REQUIRED)
    private String lastName;

    @Past(message = DATE_OF_BIRTH_PAST)
    private LocalDate dateOfBirth;

    @Email(message = EMAIL_FORMAT_INVALID)
    @Column(unique = true, nullable = false)
    private String email;

    @PhoneNumber
    @Column(unique = true, nullable = false)
    private String phoneNumber;

    @Password
    @Column(nullable = false)
    private String password;

    @NotNull(message =USER_TYPE_REQUIRED)
    @Column(name = "user_type_id", nullable = false)
    private UserType userType;

    public User(String firstName, String lastName, LocalDate dateOfBirth, String email, String phoneNumber, String password) {
        userType = UserType.PASSENGER;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
    }

    public User() {
        userType = UserType.PASSENGER;
    }

    public void changeUserRoleToDriver(){
        if(userType == UserType.DRIVER){
            throw new ActionNotAllowedException(String.format(DRIVER_CANNOT_CHANGE_TO_DRIVER, id));
        }
        userType = UserType.DRIVER;
    }

    public void changeDriverRoleToUser(){
        if(userType == UserType.PASSENGER){
            throw new ActionNotAllowedException(String.format(USER_CANNOT_CHANGE_TO_USER, id));
        }
        userType = UserType.PASSENGER;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return Objects.equals(dateOfBirth, user.dateOfBirth)
                && Objects.equals(email, user.email)
                && Objects.equals(phoneNumber, user.phoneNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dateOfBirth, email, phoneNumber);
    }
}