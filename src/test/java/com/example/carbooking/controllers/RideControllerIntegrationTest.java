package com.example.carbooking.controllers;

import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.util.ObjectToJsonStringConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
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
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/scripts/populate_ride.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RideControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static User driver;
    private static Ride ride;
    private static User passenger;
    private static RideDTO rideDTO;

    @BeforeEach
    void setUp() {
        driver = new User("Owner", "Test", LocalDate.of(1980, 5, 20),
                "owner@example.com", "1234567890", "Password1");
        driver.changeUserRoleToDriver();
        driver.setId(1);
        passenger = new User("Passenger", "Example", LocalDate.of(1995, 6, 15),
                "passenger@example.com", "072983746", "Password2");
        passenger.setId(2);
        ride = new Ride(LocalDateTime.of(2030, 12, 1, 8, 0),
                "City A", "City B", 3, driver);
        ride.setId(1);
        rideDTO = new RideDTO(ride.getId(), LocalDateTime.of(2030, 12, 1, 0, 0),
                "City A", "City B", 3);
    }

    @Test
    void createRide_whenUserIsDriver_shouldCreateRide() throws Exception {
        final String uri = "/rides";
        final int existingUserId = driver.getId();
        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(existingUserId))
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.destinationFrom").value(rideDTO.getDestinationFrom()));
    }

    @Test
    void createRide_whenUserIsNotDriver_shouldHandleActionNotAllowedException() throws Exception {
        final String uri = "/rides";
        final int existingPassengerId = passenger.getId();
        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(existingPassengerId))
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value(String.format(USER_IS_NOT_A_DRIVER, existingPassengerId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }


    @Test
    void createRide_whenDateOfTheRideInPast_shouldHandleMethodArgumentNotValidException() throws Exception {
        final String uri = "/rides";
        final int existingUserId = driver.getId();
        rideDTO.setDateOfTheRide(LocalDateTime.of(2002, 10, 31, 0, 0));
        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(existingUserId))
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(RIDE_DATE_FUTURE));
    }

    @Test
    void createRide_whenInvalidDestinations_shouldHandleMethodArgumentNotValidException() throws Exception {
        final String uri = "/rides";
        final int existingUserId = driver.getId();
        rideDTO.setDestinationFrom("");
        rideDTO.setDestinationTo("");

        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(existingUserId))
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[*].message", hasItems(
                        DESTINATION_FROM_REQUIRED,
                        DESTINATION_TO_REQUIRED
                )));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0})
    void createRide_whenInvalidNrOfSeats_shouldHandleMethodArgumentNotValidException(int seats) throws Exception {
        final String uri = "/rides";
        final int existingUserId = driver.getId();
        rideDTO.setAvailableSeats(seats);
        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(existingUserId))
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(AVAILABLE_SEATS_MIN));
    }

    @Test
    void getAvailableRides_whenRidesAvailable_shouldReturnRideDTOList() throws Exception {
        final String uri = "/rides";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(passenger.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(3)));
    }

    @Test
    void getAvailableRides_whenFiltersApplied_shouldReturnFilteredAvailableRides() throws Exception {
        final String uri = "/rides";
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "destinationFrom";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("userId", String.valueOf(passenger.getId()))
                        .param("destinationFrom", ride.getDestinationFrom())
                        .param("destinationTo", ride.getDestinationTo())
                        .param("minDate", "2050-01-01T00:00:00")
                        .param("maxDate", "2050-12-31T23:59:59")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir)))
                .andDo(print())
                .andExpect(jsonPath("$.content[0].destinationFrom").value(ride.getDestinationFrom()))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void deleteRide_whenRideExists_shouldDeleteRide() throws Exception {
        final int rideId = 2;
        final String uri = String.format("/rides/%d", rideId);

        mockMvc.perform(delete(uri))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateRide_whenRideExists_shouldReturnNoContent() throws Exception {
        final String uri = String.format("/rides/%d", ride.getId());

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isNoContent());
    }

    @Test
    void updateRide_whenInvalidDateOfTheRide_shouldHandleMethodArgumentNotValidException() throws Exception {
        final int validRideId = ride.getId();
        final String uri = String.format("/rides/%d", validRideId);

        rideDTO.setDateOfTheRide(LocalDateTime.of(2002, 10, 31, 0, 0));
        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(RIDE_DATE_FUTURE));
    }

    @Test
    void updateRide_whenInvalidDestination_shouldHandleMethodArgumentNotValidException() throws Exception {
        final int validRideId = ride.getId();
        final String uri = String.format("/rides/%d", validRideId);
        rideDTO.setDestinationFrom("");
        rideDTO.setDestinationTo("");

        mockMvc.perform(put(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(rideDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(DESTINATION_TO_REQUIRED))
                .andExpect(jsonPath("$.errors[1].message").value(DESTINATION_FROM_REQUIRED));
    }

    @Test
    void updateRideStatus_whenRideExists_shouldReturnNoContent() throws Exception {
        final String uri = String.format("/rides/%d/status", ride.getId());
        final String status = "Completed";

        mockMvc.perform(patch(uri)
                        .param("status", status))
                .andExpect(status().isNoContent());
    }

    @Test
    void getFullRideInfo_whenRideAndDriverInfoExist_shouldReturnRideFullInfoDTO() throws Exception {
        final String uri = String.format("/rides/%d/info", ride.getId());

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                        .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ride.getId()));
    }

    @Test
    void getFullRideInfo_whenDriverInfoDoNotExist_shouldHandleEntityNotFoundException() throws Exception {
        final int rideIdWithNonExistingDriverInfo = 4;
        final int ownerWithNoDriverInfoId = 3;
        final String uri = String.format("/rides/%d/info", rideIdWithNonExistingDriverInfo);

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, ownerWithNoDriverInfoId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void getPendingPassengers_whenPendingBookingsExist_shouldReturnPendingPassengers() throws Exception {
        final String uri = String.format("/rides/%d/pending-passengers", ride.getId());
        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andDo(print())
                .andExpect(jsonPath("$.content[0].userDTO").exists())
                .andExpect(jsonPath("$.content[0].userDTO.firstName").value(passenger.getFirstName()))
                .andExpect(jsonPath("$.content[0].rideDTO").exists())
                .andExpect(jsonPath("$.content[0].rideDTO.destinationFrom").value(ride.getDestinationFrom()));
    }

    @Test
    void getPendingPassengers_whenFiltersApplied_shouldReturnFilteredPendingPassengers() throws Exception {
        final String uri = String.format("/rides/%d/pending-passengers", ride.getId());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "ride.destinationFrom";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("destinationFrom", ride.getDestinationFrom())
                        .param("destinationTo", ride.getDestinationTo())
                        .param("minDate", "2050-01-01T00:00:00")
                        .param("maxDate", "2050-12-31T23:59:59")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir)))
                .andDo(print())
                .andExpect(jsonPath("$.content[0].rideDTO.destinationFrom").value(ride.getDestinationFrom()))
                .andExpect(jsonPath("$.content[0].rideDTO.destinationTo").value(ride.getDestinationTo()))
                .andExpect(jsonPath("$.content[0].userDTO.firstName").value(passenger.getFirstName()))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void updateBookingStatus_whenBookingExist_shouldApproveBooking() throws Exception {
        final String uri = String.format("/rides/%d/pending-passengers/%d", ride.getId(), passenger.getId());
        final String status = "Approved";

        mockMvc.perform(patch(uri)
                        .param("status", status)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingStatus").value(BookingStatus.APPROVED.toString()));
    }

    @Test
    void bookRide_whenRideIsAvailable_shouldReturnCreatedBooking() throws Exception {
        final int rideId = 3;
        final String uri = String.format("/rides/%d/bookings", rideId);

        mockMvc.perform(post(uri)
                        .param("passengerId", String.valueOf(passenger.getId()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.bookingStatus").value(BookingStatus.PENDING.toString()))
                .andExpect(jsonPath("$.userId").value(String.valueOf(passenger.getId())))
                .andExpect(jsonPath("$.rideId").value(String.valueOf(rideId)));
    }

    @Test
    void bookRide_whenPassengerIsOwner_shouldHandleActionNotAllowedException() throws Exception {
        final int rideId = 3;
        final String uri = String.format("/rides/%d/bookings", rideId);

        mockMvc.perform(post(uri)
                        .param("passengerId", String.valueOf(ride.getOwner().getId()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value(String.format(BOOKING_RULES_VIOLATION, ride.getOwner().getId())))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void bookRide_whenInsufficientSeats_shouldHandleActionNotAllowedException() throws Exception {
        final int rideIdWithInsufficientSeats = 5;
        final String uri = String.format("/rides/%d/bookings", rideIdWithInsufficientSeats);

        mockMvc.perform(post(uri)
                        .param("passengerId", String.valueOf(passenger.getId()))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.detail").value(String.format(RIDE_IS_FULL, rideIdWithInsufficientSeats)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void unsubscribeFromRide_whenBookingExists_shouldReturnNoContent() throws Exception {
        final String uri = String.format("/rides/%d/bookings/%d", ride.getId(), passenger.getId());

        mockMvc.perform(delete(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

    @ParameterizedTest
    @CsvSource({
            "GET,    /rides/%d/info",
            "GET,    /rides/%d/pending-passengers",
            "PATCH,  /rides/%d/status",
            "PATCH,  /rides/%d/pending-passengers/1",
            "PUT,    /rides/%d",
            "POST,   /rides/%d/bookings",
            "DELETE, /rides/%d",
            "DELETE, /rides/%d/bookings/1"
    })
    void whenInvalidRideId_shouldHandleConstraintViolationException(String httpMethod, String uriTemplate) throws Exception {
        final int invalidRideId = -1;
        final String uri = String.format(uriTemplate, invalidRideId);

        mockMvc.perform(buildRequestForTestingRideId(httpMethod, uri))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(RIDE_ID_GREATER_THAN_ZERO));
    }

    @ParameterizedTest
    @CsvSource({
            "GET,   /rides/%d/info",
            "POST,  /rides/%d/bookings",
            "PUT,   /rides/%d",
            "PATCH, /rides/%d/status"
    })
    void whenNonExistingRideId_shouldHandleEntityNotFoundException(String httpMethod, String uriTemplate) throws Exception {
        final int nonExistingRideId = 100;
        final String uri = String.format(uriTemplate, nonExistingRideId);

        mockMvc.perform(buildRequestForTestingRideId(httpMethod, uri))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(RIDE_NOT_FOUND_BY_ID,nonExistingRideId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "POST_USER,  /rides",
            "POST_PASSENGER,  /rides/1/bookings",
            "GET,   /rides",
            "PATCH, /rides/1/pending-passengers/%d",
            "DELETE, /rides/1/bookings/%d"
    })
    void whenInvalidUserId_shouldHandleConstraintViolationException(String httpMethod, String uriTemplate) throws Exception {
        final int invalidUserId = -1;
        final String uri = String.format(uriTemplate, invalidUserId);

        mockMvc.perform(buildRequestForTestingUserId(httpMethod, uri, invalidUserId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(USER_ID_GREATER_THAN_ZERO));
    }

    @ParameterizedTest
    @CsvSource({
            "POST_USER,       /rides",
            "POST_PASSENGER,  /rides/1/bookings"
    })
    void whenNonExistingUserId_shouldHandleEntityNotFoundException(String httpMethod, String uri) throws Exception {
        final int nonExistingUserId = 100;

        mockMvc.perform(buildRequestForTestingUserId(httpMethod, uri, nonExistingUserId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(USER_NOT_FOUND_BY_ID, nonExistingUserId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "PATCH,  /rides/%d/pending-passengers/%d",
            "DELETE, /rides/%d/bookings/%d"
    })
    void whenBookingDoNotExist_shouldHandleEntityNotFoundException(String httpMethod, String uriTemplate) throws Exception {
        final int nonExistingUserId = 100;
        final int nonExistingRideId = 100;
        final String uri = String.format(uriTemplate, nonExistingRideId, nonExistingUserId);

        mockMvc.perform(buildRequestForTestingBooking(httpMethod, uri))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(BOOKING_NOT_FOUND,nonExistingRideId, nonExistingUserId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "PATCH, /rides/%d/status",
            "PATCH, /rides/%d/pending-passengers/%d"
    })
    void whenBlankStatus_shouldHandleConstraintViolationException(String httpMethod, String uriTemplate) throws Exception {
        final int existingUserId = passenger.getId();
        final int existingRideId = ride.getId();
        final String uri = String.format(uriTemplate, existingRideId, existingUserId);
        final String blankStatus = "";

        mockMvc.perform(buildRequestForTestingStatus(httpMethod, uri, blankStatus))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(STATUS_NOT_BLANK));
    }

    @ParameterizedTest
    @CsvSource({
            "PATCH, /rides/%d/status",
            "PATCH, /rides/%d/pending-passengers/%d"
    })
    void whenInvalidStatus_shouldHandleIllegalArgumentException(String httpMethod, String uriTemplate) throws Exception {
        final int existingUserId = passenger.getId();
        final int existingRideId = ride.getId();
        final String uri = String.format(uriTemplate, existingRideId, existingUserId);
        final String invalidStatus = "InvalidStatus";

        mockMvc.perform(buildRequestForTestingStatus(httpMethod, uri, invalidStatus))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(String.format(INVALID_ENUMERATION_STATUS, invalidStatus)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    private MockHttpServletRequestBuilder buildRequestForTestingRideId(String method, String uri) {
        return switch (method) {
            case "GET"    -> get(uri)
                            .contentType(MediaType.APPLICATION_JSON);
            case "PATCH"  -> patch(uri)
                            .param("status", "COMPLETED")
                            .contentType(MediaType.APPLICATION_JSON);
            case "PUT"    -> put(uri)
                            .content(ObjectToJsonStringConverter.convert(rideDTO))
                            .contentType(MediaType.APPLICATION_JSON);
            case "POST"   -> post(uri)
                            .param("passengerId", String.valueOf(passenger.getId()))
                            .contentType(MediaType.APPLICATION_JSON);
            case "DELETE" -> delete(uri)
                            .contentType(MediaType.APPLICATION_JSON);
            default       -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }

    private MockHttpServletRequestBuilder buildRequestForTestingUserId(String method, String uri, int userId) {

        return switch (method) {
            case "POST_USER"        -> post(uri)
                                    .param("userId", String.valueOf(userId))
                                    .content(ObjectToJsonStringConverter.convert(rideDTO))
                                    .contentType(MediaType.APPLICATION_JSON);
            case "POST_PASSENGER"   -> post(uri)
                                    .param("passengerId", String.valueOf(userId))
                                    .contentType(MediaType.APPLICATION_JSON);
            case "GET"              -> get(uri)
                                    .param("userId", String.valueOf(userId))
                                    .contentType(MediaType.APPLICATION_JSON);
            case "PATCH"            -> patch(uri)
                                    .param("status", "COMPLETED")
                                    .contentType(MediaType.APPLICATION_JSON);
            case "DELETE"           -> delete(uri)
                                    .contentType(MediaType.APPLICATION_JSON);
            default       -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }

    private MockHttpServletRequestBuilder buildRequestForTestingBooking(String method, String uri) {
        return switch (method) {
            case "PATCH"  -> patch(uri)
                    .param("status", "APPROVED")
                    .contentType(MediaType.APPLICATION_JSON);
            case "DELETE" -> delete(uri)
                            .contentType(MediaType.APPLICATION_JSON);
            default       -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }

    private MockHttpServletRequestBuilder buildRequestForTestingStatus(String method, String uri, String status) {
        return switch (method) {
            case "PATCH"  -> patch(uri)
                            .param("status", status)
                            .contentType(MediaType.APPLICATION_JSON);
            default       -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }
}
