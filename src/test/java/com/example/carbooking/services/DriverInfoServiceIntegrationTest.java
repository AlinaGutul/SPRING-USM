package com.example.carbooking.services;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.User;
import com.example.carbooking.models.Vehicle;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static com.example.carbooking.util.constants.ErrorMessages.DRIVER_INFO_NOT_FOUND_BY_ID;
import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Sql(scripts = "/scripts/populate_driver_info.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class DriverInfoServiceIntegrationTest {

    private final DriverInfoService driverInfoService;
    private final JpaDriverInfoRepository jpaDriverInfoRepository;

    private static User user;
    private static DriverInfo driverInfo1;
    private static DriverInfoDTO driverInfoDTO1;
    private static DriverInfoDTO driverInfoDTO2;

    @BeforeAll
    static void setUp() {
        user = new User("User", "Test", LocalDate.of(1980, 5, 20),
                "owner1@example.com", "1234567890", "password1");
        user.changeUserRoleToDriver();
        user.setId(1);

        Vehicle vehicle = new Vehicle(1, "Toyota", "Camry");
        VehicleDTO vehicleDTO = new VehicleDTO(1, "Toyota", "Camry");
        driverInfo1 = new DriverInfo(user.getId(), user, 5, "REG123", vehicle);
        driverInfoDTO1 = new DriverInfoDTO(5, "REG123", vehicleDTO);
        driverInfoDTO2 = new DriverInfoDTO(1, "ABC123", vehicleDTO);
    }

    @Autowired
    DriverInfoServiceIntegrationTest(DriverInfoService driverInfoService, JpaDriverInfoRepository jpaDriverInfoRepository) {
        this.driverInfoService = driverInfoService;
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
    }

    @Test
    void createDriverInfo_whenUserExists_shouldCreateDriverInfo() {
        driverInfoService.createDriverInfo(user.getId(), driverInfoDTO1);
        DriverInfo createdDriverInfo = jpaDriverInfoRepository.findById(user.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, user.getId())));

        assertThat(createdDriverInfo.getVehicle().getVendor()).isEqualTo(driverInfo1.getVehicle().getVendor());
    }

    @Test
    void createDriverInfo_whenUserDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unexistingUserId = 100;

        assertThatThrownBy(() -> driverInfoService.createDriverInfo(unexistingUserId, driverInfoDTO1))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, unexistingUserId));
    }

    @Test
    void getDriverInfoById_whenDriverInfoExists_shouldReturnDriverInfoDTO() {
        final int existingDriverInfoId = 2;
        final DriverInfoDTO result = driverInfoService.getDriverInfoById(existingDriverInfoId);

        assertThat(result.getYearsOfExperience()).isEqualTo(driverInfoDTO2.getYearsOfExperience());
    }


    @Test
    void getDriverInfoById_whenDriverInfoDoesNotExist_shouldThrowEntityNotFoundException() {
        final int unexistingDriverInfoId = 100;

        assertThatThrownBy(() -> driverInfoService.getDriverInfoById(unexistingDriverInfoId))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, unexistingDriverInfoId));
    }
}