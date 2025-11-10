package com.example.carbooking.controllers;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.util.ObjectToJsonStringConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static com.example.carbooking.util.constants.ValidationMessages.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/scripts/populate_driver_info.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class DriverInfoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    private DriverInfoDTO driverInfoDTO1;
    private DriverInfoDTO driverInfoDTO2;

    @BeforeEach
    void setUp() {
        VehicleDTO vehicleDTO = new VehicleDTO(1, "Toyota", "Camry");
        driverInfoDTO1 = new DriverInfoDTO(5, "REG123", vehicleDTO);
        driverInfoDTO2 = new DriverInfoDTO(1, "ABC123", vehicleDTO);
    }

    @Test
    void createDriverInfo_whenUserExists_shouldCreateDriverInfo() throws Exception {
        final int existingUserId = 1;
        final String uri = String.format("/driver-info/%d", existingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void createDriverInfo_whenUserDoNotExists_shouldHandleEntityNotFoundException() throws Exception {
        final int nonExistingUserId = 100;
        final String uri = String.format("/driver-info/%d", nonExistingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(USER_NOT_FOUND_BY_ID, nonExistingUserId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void createDriverInfo_whenNonExistingVehicle_shouldHandleEntityNotFoundException() throws Exception {
        final int existingUserId = 1;
        final String invalidVendor = "InvalidVendor";
        driverInfoDTO1.getVehicleDTO().setVendor(invalidVendor);
        final String uri = String.format("/driver-info/%d", existingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR,
                        driverInfoDTO1.getVehicleDTO().getModel(), driverInfoDTO1.getVehicleDTO().getVendor())))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void createDriverInfo_whenInvalidUserId_shouldHandleConstraintViolationException() throws Exception {
        final int invalidUserId = -1;

        final String uri = String.format("/driver-info/%d", invalidUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(USER_ID_GREATER_THAN_ZERO));
    }

    @Test
    void createDriverInfo_whenInvalidYearsOfExperience_shouldHandleMethodArgumentNotValidException() throws Exception {
        final int existingUserId = 1;
        driverInfoDTO1.setYearsOfExperience(0);
        final String uri = String.format("/driver-info/%d", existingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(YEARS_OF_EXPERIENCE_MIN));
    }

    @Test
    void createDriverInfo_whenNonUniqueRegistrationNumber_shouldHandleMethodArgumentNotValidException() throws Exception {
        final int existingUserId = 1;
        final String existingRegistrationNumber = driverInfoDTO2.getRegistrationNumber();
        driverInfoDTO1.setRegistrationNumber(existingRegistrationNumber);
        final String uri = String.format("/driver-info/%d", existingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(REGISTRATION_UNIQUE_REQUIRED))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void createDriverInfo_whenNullVehicle_shouldHandleMethodArgumentNotValidException() throws Exception {
        final int existingUserId = 1;
        driverInfoDTO1.setVehicleDTO(null);
        final String uri = String.format("/driver-info/%d", existingUserId);
        String requestBody = ObjectToJsonStringConverter.convert(driverInfoDTO1);

        mockMvc.perform(post(uri)
                        .content(requestBody)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(VEHICLE_NOT_NULL));
    }

    @Test
    void getDriverInfoById_whenValidUserIdAndDriverInfoExists_shouldReturnDriverInfoDTO() throws Exception {
        final int existingDriverInfoId = 2;
        final String uri = String.format("/driver-info/%d", existingDriverInfoId);

        mockMvc.perform(get(uri)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value(driverInfoDTO2.getRegistrationNumber()));
    }

    @Test
    void getDriverInfoById_whenDriverInfoDoNotExists_shouldHandleEntityNotFoundException() throws Exception {
        final int nonExistingDriverInfoId = 100;
        final String uri = String.format("/driver-info/%d", nonExistingDriverInfoId);

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, nonExistingDriverInfoId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @Test
    void getDriverInfoById_whenInvalidUserId_shouldHandleConstraintViolationException() throws Exception {
        final int invalidDriverInfoId = -1;
        final String uri = String.format("/driver-info/%d", invalidDriverInfoId);

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(USER_ID_GREATER_THAN_ZERO));
    }
}
