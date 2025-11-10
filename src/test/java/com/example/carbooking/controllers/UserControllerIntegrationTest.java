package com.example.carbooking.controllers;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.UserFullInfoDTO;
import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.util.ObjectToJsonStringConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static com.example.carbooking.util.constants.ValidationMessages.*;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/scripts/populate_user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private User user;
    private UserFullInfoDTO userFullInfoDTO;
    private UserFullInfoDTO newUserDTO;
    private UserFullInfoDTO invalidNewUserDTO;
    private DriverInfoDTO driverInfoDTO;
    private static Ride existingBookedRide;
    private static Ride existingPendingRide;

    @BeforeEach
    void setUp() {
        VehicleDTO vehicleDTO = new VehicleDTO(1, "Toyota", "Corolla");

        user = new User("User1", "Test", LocalDate.of(1990, 1, 1),
                "user1@example.com", "069889080", "Password1");
        user.setId(1);
        userFullInfoDTO = new UserFullInfoDTO("User1", "Test", LocalDate.of(1990, 1, 1),
                "user1@example.com", "069889080", "Password1");

        newUserDTO = new UserFullInfoDTO("newUser", "Test", LocalDate.of(1990, 1, 1),
                "newUser@example.com", "069889092", "Password1");

        invalidNewUserDTO = new UserFullInfoDTO("", "",
                LocalDate.of(2090, 1, 1),
                "invalidEmail.com", "123456789", "password1");
        existingPendingRide = new Ride(LocalDateTime.of(2050, 12, 1, 8, 0),
                "City A", "City B", 3, null);
        existingBookedRide = new Ride(LocalDateTime.of(2050, 12, 1, 8, 0),
                "City C", "City D", 0, null);
        driverInfoDTO = new DriverInfoDTO(5, "AAA123", vehicleDTO);
    }

    @Test
    void createUser_whenUserFullInfoDTOIsValid_shouldCreateUser() throws Exception {
        final String uri = "/users";
        final int createdUserId = 5;
        final String findCreatedUserUri = String.format("/users/%d", createdUserId);

        mockMvc.perform(post(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .content(ObjectToJsonStringConverter.convert(newUserDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value(newUserDTO.getFirstName()));


        mockMvc.perform(get(findCreatedUserUri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(newUserDTO.getFirstName()));
    }

    @ParameterizedTest
    @CsvSource({
            "password",
            "Password",
            "Passwd",
            "A1234"
    })
    void createUser_whenInvalidPassword_shouldHandleMethodArgumentNotValidException(String invalidPassword) throws Exception {
        final String uri = "/users";
        newUserDTO.setPassword(invalidPassword);

        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(newUserDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(PASSWORD_FORMAT_INVALID));
    }

    @Test
    void deleteUser_shouldDeleteUserAndDriverInfo() throws Exception {
        final int userId = 3;
        final String uri = String.format("/users/%d", userId);

        mockMvc.perform(delete(uri))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateUser_whenUserExistsAndValidDTO_shouldUpdateUser() throws Exception {
        final String uri = String.format("/users/%d", user.getId());
        userFullInfoDTO.setFirstName("NewName");

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(userFullInfoDTO)))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(userFullInfoDTO.getFirstName()));
    }

    @Test
    void getUserById_whenUserExists_shouldReturnUserDTO() throws Exception {
        final String uri = String.format("/users/%d", user.getId());

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value(user.getFirstName()));
    }

    @Test
    void getUserByEmail_whenUserExists_shouldReturnUserDTO() throws Exception {
        final String uri = "/users/info";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("email", userFullInfoDTO.getEmail()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(userFullInfoDTO.getEmail()));
    }

    @Test
    void getUserByEmail_whenUserDoNotExists_shouldHandleEntityNotFoundException() throws Exception {
        final String uri = "/users/info";
        final String nonExistingEmail = "nonExisting@email.com";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("email", nonExistingEmail))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(USER_NOT_FOUND_BY_EMAIL, nonExistingEmail)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void upgradeToDriver_whenUserExists_shouldUpgradeUserToDriver() throws Exception {
        final String uri = String.format("/users/%d/type", user.getId());

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(driverInfoDTO)))
                .andExpect(status().isNoContent());
    }

    @Test
    void upgradeToDriver_whenNonUniqueRegNumber_shouldHandleIllegalArgumentException() throws Exception {
        final String uri = String.format("/users/%d/type", user.getId());
        final String nonUniqueRegNumber = "ABC123";
        driverInfoDTO.setRegistrationNumber(nonUniqueRegNumber);

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(driverInfoDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(REGISTRATION_UNIQUE_REQUIRED))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void upgradeToDriver_whenInvalidDriverDTO_shouldHandleMethodArgumentNotValidException() throws Exception {
        final String uri = String.format("/users/%d/type", user.getId());
        driverInfoDTO.setRegistrationNumber("");
        driverInfoDTO.setYearsOfExperience(0);
        driverInfoDTO.setVehicleDTO(null);

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(driverInfoDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[*].message", hasItems(
                        YEARS_OF_EXPERIENCE_MIN,
                        REGISTRATION_NUMBER_REQUIRED,
                        VEHICLE_NOT_NULL
                )));
    }

    @Test
    void downgradeToUser_whenUserExists_shouldDowngradeToPassenger() throws Exception {
        final int driverId = 4;
        final String uri = String.format("/users/%d/type", driverId);

        mockMvc.perform(delete(uri))
                .andExpect(status().isNoContent());
    }

    @Test
    void getBookedRides_whenApprovedBookingsExist_shouldReturnBookedRides() throws Exception {
        final String uri = String.format("/users/%d/booked-rides", user.getId());

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").exists());
    }

    @Test
    void getBookedRides_whenFiltersApplied_shouldReturnFilteredBookedRides() throws Exception {
        final String uri = String.format("/users/%d/booked-rides", user.getId());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "ride.dateOfTheRide";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .param("destinationFrom", existingBookedRide.getDestinationFrom())
                        .param("destinationTo", existingBookedRide.getDestinationTo())
                        .param("minDate", "2050-01-01T00:00:00")
                        .param("maxDate", "2050-12-31T23:59:59")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].destinationFrom").value(existingBookedRide.getDestinationFrom()))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void getPendingRides_whenPendingBookingsExist_shouldReturnPendingRides() throws Exception {
        final String uri = String.format("/users/%d/pending-rides", user.getId());

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }

    @Test
    void getPendingRides_whenFiltersApplied_shouldReturnFilteredPendingRides() throws Exception {
        final String uri = String.format("/users/%d/pending-rides", user.getId());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "ride.dateOfTheRide";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .param("destinationFrom", existingPendingRide.getDestinationFrom())
                        .param("destinationTo", existingPendingRide.getDestinationTo())
                        .param("minDate", "2050-01-01T00:00:00")
                        .param("maxDate", "2050-12-31T23:59:59")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].destinationFrom").value(existingPendingRide.getDestinationFrom()))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void getCreatedRides_whenRidesExistForUser_shouldReturnRideDTOList() throws Exception {
        final int driverId = 2;
        final String uri = String.format("/users/%d/created-rides", driverId);

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").exists());
    }

    @Test
    void getCreatedRides_whenFiltersApplied_shouldReturnFilteredCreatedRides() throws Exception {
        final int driverId = 2;
        final String uri = String.format("/users/%d/created-rides", driverId);
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "dateOfTheRide";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .param("destinationFrom", existingPendingRide.getDestinationFrom())
                        .param("destinationTo", existingPendingRide.getDestinationTo())
                        .param("minDate", "2050-01-01T00:00:00")
                        .param("maxDate", "2050-12-31T23:59:59")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.content[0].destinationFrom").value(existingPendingRide.getDestinationFrom()))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @ParameterizedTest
    @CsvSource({
            "POST_INVALID_USER_DTO, /users",
            "PUT_INVALID_USER_DTO,  /users/%d"
    })
    void whenUserFullInfoDTOIsInvalid_shouldHandleMethodArgumentNotValidException(String httpMethod, String uriTemplate) throws Exception {
        final int validUserId = 1;
        final String uri = String.format(uriTemplate, validUserId);

        mockMvc.perform(buildRequestForTesting(httpMethod, uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[*].message", hasItems(
                        FIRST_NAME_REQUIRED,
                        LAST_NAME_REQUIRED,
                        DATE_OF_BIRTH_PAST,
                        EMAIL_FORMAT_INVALID,
                        PHONE_NUMBER_FORMAT_INVALID,
                        PASSWORD_FORMAT_INVALID
                )));
    }

    @ParameterizedTest
    @CsvSource({
            "GET,                  /users/%d",
            "GET,                  /users/%d/booked-rides",
            "GET,                  /users/%d/pending-rides",
            "GET,                  /users/%d/created-rides",
            "DELETE,               /users/%d",
            "DELETE,               /users/%d/type",
            "PUT_VALID_USER_DTO,   /users/%d",
            "PUT_VALID_DRIVER_DTO, /users/%d/type"
    })
    void whenInvalidUserId_shouldHandleConstraintViolationException(String httpMethod, String uriTemplate) throws Exception {
        final int invalidUserId = -1;
        final String uri = String.format(uriTemplate, invalidUserId);

        mockMvc.perform(buildRequestForTesting(httpMethod, uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(USER_ID_GREATER_THAN_ZERO));
    }

    @ParameterizedTest
    @CsvSource({
            "GET,                  /users/%d",
            "DELETE,               /users/%d/type",
            "PUT_VALID_USER_DTO,   /users/%d",
            "PUT_VALID_DRIVER_DTO, /users/%d/type"
    })
    void whenNonExistingUserId_shouldHandleEntityNotFoundException(String httpMethod, String uriTemplate) throws Exception {
        final int nonExistingUserId = 100;
        final String uri = String.format(uriTemplate, nonExistingUserId);

        mockMvc.perform(buildRequestForTesting(httpMethod, uri))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(USER_NOT_FOUND_BY_ID, nonExistingUserId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "PUT_VALID_USER_DTO,  /users/%d",
            "POST_VALID_USER_DTO, /users"
    })
    void whenNonUniqueEmail_shouldHandleIllegalArgumentException(String httpMethod, String uriTemplate) throws Exception {
        final int newUserId = 4;
        final String existingUserEmail = userFullInfoDTO.getEmail();
        final String uri = String.format(uriTemplate, newUserId);
        newUserDTO.setEmail(existingUserEmail);

        mockMvc.perform(buildRequestForTesting(httpMethod, uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(EMAIL_UNIQUE_REQUIRED))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "PUT_VALID_USER_DTO,  /users/%d",
            "POST_VALID_USER_DTO, /users"
    })
    void whenNonUniquePhoneNumber_shouldHandleIllegalArgumentException(String httpMethod, String uriTemplate) throws Exception {
        final int newUserId = 4;
        final String existingPhoneNumber = userFullInfoDTO.getPhoneNumber();
        final String uri = String.format(uriTemplate, newUserId);
        newUserDTO.setPhoneNumber(existingPhoneNumber);

        mockMvc.perform(buildRequestForTesting(httpMethod, uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(PHONE_NUMBER_UNIQUE_REQUIRED))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    private MockHttpServletRequestBuilder buildRequestForTesting(String method, String uri) {

        return switch (method) {
            case "PUT_VALID_USER_DTO"   -> put(uri)
                                        .content(ObjectToJsonStringConverter.convert(newUserDTO))
                                        .contentType(MediaType.APPLICATION_JSON);
            case "PUT_INVALID_USER_DTO" -> put(uri)
                                        .content(ObjectToJsonStringConverter.convert(invalidNewUserDTO))
                                        .contentType(MediaType.APPLICATION_JSON);
            case "PUT_VALID_DRIVER_DTO" -> put(uri)
                                        .content(ObjectToJsonStringConverter.convert(driverInfoDTO))
                                        .contentType(MediaType.APPLICATION_JSON);
            case "DELETE"               -> delete(uri)
                                        .contentType(MediaType.APPLICATION_JSON);
            case "GET"                  -> get(uri)
                                        .contentType(MediaType.APPLICATION_JSON);
            case "POST_VALID_USER_DTO"  -> post(uri)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(ObjectToJsonStringConverter.convert(newUserDTO));
            case "POST_INVALID_USER_DTO" -> post(uri)
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(ObjectToJsonStringConverter.convert(invalidNewUserDTO));
            default       -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }
}
