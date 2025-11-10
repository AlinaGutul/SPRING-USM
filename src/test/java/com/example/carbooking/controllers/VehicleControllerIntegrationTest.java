package com.example.carbooking.controllers;

import com.example.carbooking.dto.VehicleDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static com.example.carbooking.util.constants.ValidationMessages.MODEL_NAME_REQUIRED;
import static com.example.carbooking.util.constants.ValidationMessages.VENDOR_NAME_REQUIRED;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/scripts/populate_vehicle.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class VehicleControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final VehicleDTO vehicleDTO = new VehicleDTO(1, "Honda", "Civic");


    @Test
    void getAllUniqueVendors_shouldReturnListOfUniqueVendors() throws Exception {
        final String uri = "/vehicles/vendors";

        mockMvc.perform(get(uri)
                    .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(vehicleDTO.getVendor()));
    }

    @Test
    void getAllUniqueVendors_whenFiltersApplied_shouldReturnFilteredUniqueVendors() throws Exception {
        final String uri = "/vehicles/vendors";
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "vendor";
        final String sortDir = "asc";

        mockMvc.perform(get(uri)
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(vehicleDTO.getVendor()))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void getAllModelsForVendors_whenVendorExists_shouldReturnListOfModels() throws Exception {
        final String uri = String.format("/vehicles/%s/models", vehicleDTO.getVendor());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "model";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(vehicleDTO.getModel()));
    }

    @Test
    void getAllModelsForVendors_whenFiltersApplied_shouldReturnFilteredListOfModels() throws Exception {
        final String uri = String.format("/vehicles/%s/models", vehicleDTO.getVendor());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "model";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0]").value(vehicleDTO.getModel()))
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    @Test
    void findMatchingVehicle_whenVehicleExists_shouldReturnVehicle() throws Exception {
        final String uri = "/vehicles";
        mockMvc.perform(get(uri)
                .contentType(MediaType.APPLICATION_JSON)
                        .param("model", vehicleDTO.getModel())
                        .param("vendor", vehicleDTO.getVendor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vendor").value(vehicleDTO.getVendor()))
                .andExpect(jsonPath("$.model").value(vehicleDTO.getModel()));
    }

    @Test
    void findMatchingVehicle_whenBlankParams_shouldHandleConstraintViolationException() throws Exception {
        final String uri = "/vehicles";
        final String blankModel = "";
        final String blankVendor = "";
        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("model", blankModel)
                        .param("vendor", blankVendor))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[*].message", hasItems(
                        VENDOR_NAME_REQUIRED,
                        MODEL_NAME_REQUIRED)));
    }

    @Test
    void findMatchingVehicle_whenInvalidModel_shouldHandleEntityNotFoundException() throws Exception {
        final String uri = "/vehicles";
        final String invalidModel = "invalidModel";
        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("model", invalidModel)
                        .param("vendor", vehicleDTO.getVendor()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail")
                        .value(String.format(VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR, invalidModel, vehicleDTO.getVendor())))
                .andExpect(jsonPath("$.instance").value(uri));
    }
}
