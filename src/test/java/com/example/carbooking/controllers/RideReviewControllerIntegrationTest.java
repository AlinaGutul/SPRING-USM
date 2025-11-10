package com.example.carbooking.controllers;

import com.example.carbooking.dto.RideReviewCreateDTO;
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

import static com.example.carbooking.util.constants.ErrorMessages.*;
import static com.example.carbooking.util.constants.ValidationMessages.*;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Sql(scripts = "/scripts/populate_ride_review.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RideReviewControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private RideReviewCreateDTO reviewCreateDTO;

    @BeforeEach
    void setUp() {
        reviewCreateDTO = new RideReviewCreateDTO(1, 2, 4.5f,
                "Great ride, very friendly!");
    }

    @Test
    void createReview_whenReviewerAndRevieweeExist_shouldCreateReview() throws Exception {
        final String uri = "/reviews";

        mockMvc.perform(post(uri)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(ObjectToJsonStringConverter.convert(reviewCreateDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.comment").value(reviewCreateDTO.getComment()));
    }

    @ParameterizedTest
    @CsvSource({
            "POST_REVIEWEE, /reviews, "    + REVIEWEE_ID_GREATER_THAN_ZERO,
            "POST_REVIEWER, /reviews, "    + REVIEWER_ID_GREATER_THAN_ZERO,
            "GET,           /reviews/%d, " + REVIEWEE_ID_GREATER_THAN_ZERO
    })
    void whenInvalidUserId_shouldHandleMethodArgumentNotValidException(String httpMethod, String uriTemplate,
                                                                    String validationMessage) throws Exception {
        final int invalidUserId = -1;
        final String uri = String.format(uriTemplate, invalidUserId);

        mockMvc.perform(buildRequestForTestingUserId(httpMethod, uri, invalidUserId))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(validationMessage));
    }

    @ParameterizedTest
    @CsvSource({
            "POST_REVIEWEE, /reviews",
            "POST_REVIEWER, /reviews"
    })
    void whenNonExistentUserId_shouldHandleEntityNotFoundException(String httpMethod, String uriTemplate) throws Exception {
        final int nonExistingUserId = 100;
        final String uri = String.format(uriTemplate, nonExistingUserId);

        mockMvc.perform(buildRequestForTestingUserId(httpMethod, uri, nonExistingUserId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(String.format(USER_NOT_FOUND_BY_ID, nonExistingUserId)))
                .andExpect(jsonPath("$.instance").value(uri));
    }

    @ParameterizedTest
    @CsvSource({
            "-1, " + RATING_MIN,
            "6, "  + RATING_MAX,
            "10, " + RATING_MAX
    })
    void createReview_whenInvalidRating_shouldHandleMethodArgumentNotValidException(int rating, String validationMessage) throws Exception {
        final String uri = "/reviews";
        reviewCreateDTO.setRating(rating);

        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(reviewCreateDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(validationMessage));
    }

    @Test
    void createReview_whenInvalidComment_shouldHandleMethodArgumentNotValidException() throws Exception {
        final String uri = "/reviews";
        reviewCreateDTO.setComment("");

        mockMvc.perform(post(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(ObjectToJsonStringConverter.convert(reviewCreateDTO)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(INVALID_PARAMETERS))
                .andExpect(jsonPath("$.instance").value(uri))
                .andExpect(jsonPath("$.errors[0].message").value(COMMENT_REQUIRED));
    }

    @Test
    void getReviewsForReviewee_whenReviewsExist_shouldReturnListOfRideReviewDTOs() throws Exception {
        final String uri = String.format("/reviews/%s", reviewCreateDTO.getRevieweeId());

        mockMvc.perform(get(uri)
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                .andDo(print())
                    .andExpect(jsonPath("$.content[0]").exists());
    }

    @Test
    void getReviewsForReviewee_whenFiltersApplied_shouldReturnFilteredRideReviewDTOs() throws Exception {
        final String uri = String.format("/reviews/%s", reviewCreateDTO.getRevieweeId());
        Pageable page = PageRequest.of(0, 2);
        final String sortParam = "rating";
        final String sortDir = "desc";

        mockMvc.perform(get(uri)
                        .contentType(MediaType.APPLICATION_JSON)
                        .param("minRating", "4.3")
                        .param("maxRating", "5")
                        .param("page", String.valueOf(page.getPageNumber()))
                        .param("size", String.valueOf(page.getPageSize()))
                        .param("sort", String.format("%s,%s",sortParam, sortDir)))
                .andDo(print())
                .andExpect(jsonPath("$.content[0].reviewerFirstName").value("User1"))
                .andExpect(jsonPath("$.content[0].reviewerLastName").value("Reviewer"))
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.pageable.pageNumber").value(page.getPageNumber()))
                .andExpect(jsonPath("$.pageable.pageSize").value(page.getPageSize()))
                .andExpect(jsonPath("$.pageable.sort.sorted").value("true"));
    }

    private MockHttpServletRequestBuilder buildRequestForTestingUserId(String method, String uri, int userId) {

        return switch (method) {
            case "POST_REVIEWEE" -> {
                reviewCreateDTO.setRevieweeId(userId);
                yield post(uri)
                        .content(ObjectToJsonStringConverter.convert(reviewCreateDTO))
                        .contentType(MediaType.APPLICATION_JSON);
            }
            case "POST_REVIEWER" -> {
                reviewCreateDTO.setReviewerId(userId);
                yield post(uri)
                        .content(ObjectToJsonStringConverter.convert(reviewCreateDTO))
                        .contentType(MediaType.APPLICATION_JSON);
            }
            case "GET" -> get(uri)
                    .contentType(MediaType.APPLICATION_JSON);
            default -> throw new IllegalArgumentException(String.format(UNSUPPORTED_HTTP_METHOD, method));
        };
    }
}
