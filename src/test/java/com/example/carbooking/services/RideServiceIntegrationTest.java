package com.example.carbooking.services;

import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.RideFullInfoDTO;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.jpa.JpaRideRepository;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Sql(scripts = "/scripts/populate_ride.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RideServiceIntegrationTest {

    private final JpaRideRepository jpaRideRepository;
    private final RideService rideService;

    private static User driver;
    private static Ride ride;
    private static User passenger;
    private static RideDTO rideDTO;

    @BeforeAll
    static void setUp() {
        driver = new User("Owner", "Test", LocalDate.of(1980, 5, 20),
                "owner@example.com", "069874639", "Password1");
        driver.changeUserRoleToDriver();
        driver.setId(1);
        passenger = new User("Passenger1", "Example", LocalDate.of(1995, 6, 15),
                "passenger1@example.com", "067774639", "Password2");
        passenger.setId(2);
        ride = new Ride(LocalDateTime.of(2050, 12, 1, 8, 0),
                "City A", "City B", 3, driver);
        ride.setId(1);
        rideDTO = new RideDTO(ride.getId(), LocalDateTime.of(2050, 12, 1, 0, 0),
                "City A", "City B", 3);
    }

    @Autowired
    RideServiceIntegrationTest(JpaRideRepository jpaRideRepository, RideService rideService) {
        this.jpaRideRepository = jpaRideRepository;
        this.rideService = rideService;
    }

    @Test
    void createRide_whenUserIsNotDriver_shouldThrowActionNotAllowedException() {
        assertThatThrownBy(() -> rideService.createRide(rideDTO, passenger.getId()))
                .isInstanceOf(ActionNotAllowedException.class)
                .hasMessageContaining(String.format(USER_IS_NOT_A_DRIVER, passenger.getId()));
    }

    @Test
    void deleteRide_whenRideExists_shouldDeleteRide() {
        final int existentRideId = 2;
        rideService.deleteRide(existentRideId);

        assertThat(jpaRideRepository.findById(existentRideId)).isEmpty();
    }

    @Test
    void updateRide_whenRideExists_shouldUpdateRide() {
        final String newDestination = "New Destination";
        rideDTO.setDestinationTo(newDestination);

        rideService.updateRide(rideDTO);
        Ride updatedRide = jpaRideRepository.findById(rideDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideDTO.getId())));

        assertThat(updatedRide.getDestinationTo()).isEqualTo(newDestination);
    }

    @Test
    void updateRideStatus_whenRideExists_shouldUpdateRideStatus() {
        final String status = "completed";
        final int rideId = ride.getId();

        rideService.updateRideStatus(rideId, status);
        final Ride completedRide = jpaRideRepository.findById(rideId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideId)));

        assertThat(completedRide.getRideStatus()).isEqualTo(RideStatus.COMPLETED);
    }

    @Test
    void updateRideStatus_whenInvalidRideId_shouldThrowEntityNotFoundException() {
        final String status = "completed";
        final int invalidRideId = 100;

        assertThatThrownBy(() -> rideService.updateRideStatus(invalidRideId, status))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(RIDE_NOT_FOUND_BY_ID, invalidRideId));
    }

    @Test
    void updateRideStatus_whenInvalidStatus_shouldThrowIllegalArgumentException() {
        final String status = "invalidStatus";
        final int rideId = ride.getId();

        assertThatThrownBy(() -> rideService.updateRideStatus(rideId, status))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.format(INVALID_ENUMERATION_STATUS, status));
    }

    @Test
    void updateRideStatus_whenNullStatus_shouldThrowIllegalArgumentException() {
        final int rideId = ride.getId();

        assertThatThrownBy(() -> rideService.updateRideStatus(rideId, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining(String.format(NULL_ENUMERATION_STATUS));
    }

    @Test
    void getCreatedRides_whenRidesExistForUser_shouldReturnRideDTOList() {
        final Page<RideDTO> result = rideService.getCreatedRides(driver.getId(), null,
                null, null, null, PageRequest.of(0, 2));

        assertThat(result).anyMatch(r -> r.getId() == rideDTO.getId());
    }

    @Test
    void getAvailableRides_whenRidesAvailable_shouldReturnRideDTOList() {
        final Page<RideDTO> result = rideService.getAvailableRides(passenger.getId(), null, null,
                null, null, null, PageRequest.of(0, 2));

        assertThat(result).anyMatch(r -> r.getId() == rideDTO.getId());
    }

    @Test
    void getFullRideInfo_whenRideAndDriverInfoExist_shouldReturnRideFullInfoDTO() {
        final RideFullInfoDTO result = rideService.getFullRideInfo(ride.getId());

        assertThat(result).isNotNull();
    }

    @Test
    void getFullRideInfo_whenRideDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unknownRideId = 100;
        assertThatThrownBy(() -> rideService.getFullRideInfo(unknownRideId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(RIDE_NOT_FOUND_BY_ID, unknownRideId));
    }

    @Test
    void getFullRideInfo_whenDriverInfoDoesNotExist_shouldThrowEntityNotFoundException() {
        final int invalidRideId = 2;
        assertThatThrownBy(() -> rideService.getFullRideInfo(invalidRideId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, invalidRideId));

    }
}