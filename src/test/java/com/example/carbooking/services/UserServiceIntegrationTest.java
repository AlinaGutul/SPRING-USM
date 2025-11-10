package com.example.carbooking.services;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.UserDTO;
import com.example.carbooking.dto.UserFullInfoDTO;
import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_EMAIL;
import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_ID;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@Sql(scripts = "/scripts/populate_user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class UserServiceIntegrationTest {

    private final UserService userService;
    private final JpaUserRepository jpaUserRepository;
    private final JpaDriverInfoRepository jpaDriverInfoRepository;

    private static User user;
    private static UserFullInfoDTO userFullInfoDTO;
    private static DriverInfoDTO driverInfoDTO;

    @BeforeAll
    static void setUp() {
        VehicleDTO vehicleDTO = new VehicleDTO(1, "Toyota", "Corolla");

        user = new User("User1", "Test", LocalDate.of(1990, 1, 1),
                "user1@example.com", "089775365", "Password1");
        user.setId(1);
        userFullInfoDTO = new UserFullInfoDTO("User1", "Test", LocalDate.of(1990, 1, 1),
                "user1@example.com", "067554376", "Password1");

        driverInfoDTO = new DriverInfoDTO(5, "AAA123", vehicleDTO);
    }

    @Autowired
    UserServiceIntegrationTest(UserService userService, JpaUserRepository jpaUserRepository, JpaDriverInfoRepository jpaDriverInfoRepository) {
        this.userService = userService;
        this.jpaUserRepository = jpaUserRepository;
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
    }

    @Test
    void createUser_shouldCreateUser() {
        final UserFullInfoDTO newUser = new UserFullInfoDTO("newUser", "Test", LocalDate.of(1990, 1, 1),
                "newUser@example.com", "089776543", "Password1");

        userService.createUser(newUser);

        final User createdUser = jpaUserRepository.findByEmail(newUser.getEmail())
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_EMAIL, newUser.getEmail())));
        assertThat(createdUser.getFirstName()).isEqualTo(newUser.getFirstName());
    }

    @Test
    void deleteUser_shouldDeleteUserAndDriverInfo() {
        final int existingUserId = 3;
        userService.deleteUser(existingUserId);

        assertAll(
                () -> assertThat(jpaUserRepository.findById(existingUserId)).isEmpty(),
                () -> assertThat(jpaDriverInfoRepository.findById(existingUserId)).isEmpty()
        );
    }

    @Test
    void updateUser_whenUserExists_shouldUpdateUser() {
        userFullInfoDTO.setFirstName("NewName");

        userService.updateUser(user.getId(), userFullInfoDTO);
        final User updatedUser = jpaUserRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_EMAIL, user.getId())));

        assertThat(updatedUser.getFirstName()).isEqualTo(userFullInfoDTO.getFirstName());
    }

    @Test
    void updateUser_whenUserDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unknownUserId = 100;
        userFullInfoDTO.setEmail("newEmail@gmail.com");

        assertThatThrownBy(() -> userService.updateUser(unknownUserId, userFullInfoDTO))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, unknownUserId));
    }

    @Test
    void upgradeToDriver_whenUserExists_shouldUpgradeUserToDriver() {
        userService.upgradeToDriver(user.getId(), driverInfoDTO);
        final User updatedUser = jpaUserRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, user.getId())));

        assertThat(updatedUser.getUserType()).isEqualTo(UserType.DRIVER);
    }

    @Test
    void upgradeToDriver_whenUserDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unknownUserId = 100;

        assertThatThrownBy(() -> userService.upgradeToDriver(unknownUserId, driverInfoDTO))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, unknownUserId));
    }

    @Test
    void downgradeToUser_whenUserIsDriver_shouldDowngradeToPassenger() {
        final int driverId = 2;

        userService.downgradeToUser(driverId);

        assertThat(jpaDriverInfoRepository.findById(driverId)).isEmpty();
    }

    @Test
    void getUserById_whenUserExists_shouldReturnUserDTO() {
        final UserDTO result = userService.getUserById(user.getId());

        assertThat(result.getFirstName()).isEqualTo(user.getFirstName());
    }

    @Test
    void getUserById_whenUserDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unknownUserId = 100;

        assertThatThrownBy(() -> userService.getUserById(unknownUserId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, unknownUserId));
    }

    @Test
    void getUserByEmail_whenUserExists_shouldReturnUserDTO() {
        final UserDTO result = userService.getUserByEmail(user.getEmail());

        assertThat(result.getFirstName()).isEqualTo(result.getFirstName());
    }

    @Test
    void getUserByEmail_whenUserDoesNotExist_shouldThrowEntityNotFoundException() {
        final String unknownUserEmail = "unknownUserEmail";

        assertThatThrownBy(() -> userService.getUserByEmail(unknownUserEmail))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_EMAIL, unknownUserEmail));
    }
}