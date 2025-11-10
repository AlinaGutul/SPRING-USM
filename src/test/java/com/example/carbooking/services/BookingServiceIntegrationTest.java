package com.example.carbooking.services;

import com.example.carbooking.dto.BookingDTO;
import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.UserPendingInfoDTO;
import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.jpa.JpaBookingRepository;
import com.example.carbooking.repositories.jpa.JpaRideRepository;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

@SpringBootTest
@Sql(scripts = "/scripts/populate_booking.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class BookingServiceIntegrationTest {

    private final BookingService bookingService;
    private final JpaBookingRepository jpaBookingRepository;
    private final JpaRideRepository jpaRideRepository;
    private final ModelMapper modelMapper;

    private static User owner;
    private static User passenger;
    private static Ride ride;
    private static Ride fullRide;

    @BeforeAll
    static void setUp() {
        owner = new User("Owner", "Lastname", LocalDateTime.now().toLocalDate(),
                "owner@example.com", "123456789", "password");
        owner.changeUserRoleToDriver();
        owner.setId(1);

        passenger = new User("Passenger", "Lastname", LocalDateTime.now().toLocalDate(),
                "passenger@example.com", "987654321", "password");
        passenger.setId(2);
        ride = new Ride(LocalDateTime.of(2050, 12, 1, 8, 0), "City A", "City B",
                3, owner);
        ride.setId(1);
        fullRide = new Ride(LocalDateTime.of(2050, 12, 1, 8, 0), "City A", "City B",
                3, owner);
        fullRide.setId(2);
    }

    @Autowired
    BookingServiceIntegrationTest(BookingService bookingService, JpaBookingRepository jpaBookingRepository,
                                  JpaRideRepository jpaRideRepository, ModelMapper modelMapper) {
        this.bookingService = bookingService;
        this.jpaBookingRepository = jpaBookingRepository;
        this.jpaRideRepository = jpaRideRepository;
        this.modelMapper = modelMapper;
    }

    @Test
    void bookRide_whenRideIsAvailable_shouldCreateBooking() {
        final BookingDTO result = bookingService.bookRide(ride.getId(), passenger.getId());
        final Ride updatedRide = jpaRideRepository.findById(ride.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, ride.getId())));

        assertAll(
                () -> assertThat(updatedRide.getAvailableSeats()).isEqualTo(ride.getAvailableSeats() - 1),
                () -> assertThat(result.getBookingStatus()).isEqualTo(BookingStatus.PENDING.name()),
                () -> assertThat(result.getRideId()).isEqualTo(ride.getId()),
                () -> assertThat(result.getUserId()).isEqualTo(passenger.getId())
        );
    }

    @Test
    void bookRide_whenRideDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unexistingRideId = 100;

        assertThatThrownBy(() -> bookingService.bookRide(unexistingRideId, passenger.getId()))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(RIDE_NOT_FOUND_BY_ID, unexistingRideId));
    }

    @Test
    void bookRide_whenPassengerIsRideDriver_shouldThrowActionNowAllowedException() {
        assertThatThrownBy(() -> bookingService.bookRide(ride.getId(), owner.getId()))
                .isInstanceOf(ActionNotAllowedException.class)
                .hasMessageContaining(String.format(BOOKING_RULES_VIOLATION, owner.getId()));
    }

    @Test
    void bookRide_whenRideHasNoAvailableSeats_shouldThrowActionNowAllowedException() {
        assertThatThrownBy(() -> bookingService.bookRide(fullRide.getId(), passenger.getId()))
                .isInstanceOf(ActionNotAllowedException.class)
                .hasMessageContaining(String.format(RIDE_IS_FULL, fullRide.getId()));
    }

    @Test
    void unsubscribeFromRide_whenBookingExists_shouldDeleteBooking() {
        bookingService.unsubscribeFromRide(ride.getId(), passenger.getId());
        final Ride updatedRide = jpaRideRepository.findById(ride.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, ride.getId())));
        assertAll(
                () -> assertThat(jpaBookingRepository.findByRideIdAndPassengerId(ride.getId(), passenger.getId())).isEmpty(),
                () -> assertThat(updatedRide.getAvailableSeats()).isEqualTo(ride.getAvailableSeats() + 1)
        );
    }

    @Test
    void getPendingPassengers_whenPendingBookingsExist_shouldReturnUserPendingInfoDTOList() {
        final Page<UserPendingInfoDTO> userPendingInfoList = bookingService.getPendingPassengers(ride.getId(),
                null, null, null, null, PageRequest.of(0, 2));
        assertThat(userPendingInfoList).isNotNull();
    }

    @Test
    void getBookedRides_whenApprovedBookingsExist_shouldReturnListOfRideDTOs() {
        final RideDTO rideDTO = modelMapper.map(ride, RideDTO.class);
        final Page<RideDTO> result = bookingService.getBookedRides(passenger.getId(), null,
                null, null, null, PageRequest.of(0, 2));

        assertThat(result).anyMatch(r -> r.getId() == rideDTO.getId());
    }

    @Test
    void getPendingRides_whenPendingRidesExist_shouldReturnListOfRideDTOs() {
        final RideDTO rideDTO = modelMapper.map(fullRide, RideDTO.class);
        final Page<RideDTO> result = bookingService.getPendingRides(passenger.getId(), null,
                null, null, null, PageRequest.of(0, 2));

        assertThat(result).anyMatch(r -> r.getId() == rideDTO.getId());
    }

    @Test
    void updateBookingStatus_whenBookingExistsAndValidStatus_shouldUpdateBookingStatus() {
        final int rideId = ride.getId();
        final int passengerId = 3;
        final String status = "approved";

        final BookingDTO updatedBooking = bookingService.updateBookingStatus(rideId, passengerId, status);

        assertThat(updatedBooking.getBookingStatus()).isEqualTo(BookingStatus.APPROVED.name());
    }

    @Test
    void updateBookingStatus_whenInvalidRideId_shouldThrowEntityNotFoundException() {
        final int invalidRideId = 100;
        final int passengerId = 3;
        final String status = "approved";

        assertThatThrownBy(() -> bookingService.updateBookingStatus(invalidRideId, passengerId, status))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(BOOKING_NOT_FOUND, invalidRideId, passengerId));
    }

    @Test
    void updateBookingStatus_whenInvalidPassengerId_shouldThrowEntityNotFoundException() {
        final int rideId = ride.getId();
        final int invalidPassengerId = 100;
        final String status = "approved";

        assertThatThrownBy(() -> bookingService.updateBookingStatus(rideId, invalidPassengerId, status))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(BOOKING_NOT_FOUND, rideId, invalidPassengerId));
    }

    @Test
    void updateBookingStatus_whenInvalidStatus_shouldThrowEntityNotFoundException() {
        final int rideId = ride.getId();
        final int passengerId = 3;
        final String status = "invalidStatus";

        assertThatThrownBy(() -> bookingService.updateBookingStatus(rideId, passengerId, status))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.format(INVALID_ENUMERATION_STATUS, status));
    }

    @Test
    void updateBookingStatus_whenNullStatus_shouldThrowEntityNotFoundException() {
        final int rideId = ride.getId();
        final int passengerId = 3;

        assertThatThrownBy(() -> bookingService.updateBookingStatus(rideId, passengerId, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(NULL_ENUMERATION_STATUS);
    }
}