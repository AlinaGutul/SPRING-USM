package com.example.carbooking.services;

import com.example.carbooking.dto.RideReviewCreateDTO;
import com.example.carbooking.dto.RideReviewDTO;
import com.example.carbooking.models.RideReview;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;

import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_ID;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Sql(scripts = "/scripts/populate_ride_review.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/cleanup_test_data.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
class RideReviewIntegrationTest {

    private final RideReviewService rideReviewService;

    private static User reviewer;
    private static User reviewee;
    private static RideReviewCreateDTO reviewCreateDTO;
    private static RideReview rideReview;

    @BeforeAll
    static void setUp() {
        reviewer = new User("User1", "Reviewer", LocalDate.of(1990, 1, 1),
                "reviewer1@example.com", "1111111111", "password1");
        reviewer.setId(1);
        reviewee = new User("User2", "Reviewee", LocalDate.of(1991, 2, 1),
                "reviewee1@example.com", "2222222222", "password2");
        reviewee.changeUserRoleToDriver();
        reviewee.setId(2);
        reviewCreateDTO = new RideReviewCreateDTO(reviewer.getId(), reviewee.getId(),
                4.5f, "Great ride, very friendly!");
        rideReview = new RideReview(reviewer, reviewee, 4.5f, "Great ride, very friendly!");
        rideReview.setId(1);
    }

    @Autowired
    RideReviewIntegrationTest(RideReviewService rideReviewService) {
        this.rideReviewService = rideReviewService;
    }

    @Test
    void createReview_whenReviewerAndRevieweeExist_shouldCreateReview() {
        final RideReviewDTO createdReview = rideReviewService.createReview(reviewCreateDTO);

        assertThat(createdReview.getReviewerFirstName()).isEqualTo(reviewer.getFirstName());
    }

    @Test
    void createReview_whenReviewerDoesNotExist_shouldThrowEntityNotFoundException() {
        final RideReviewCreateDTO nonexistentReviewer = new RideReviewCreateDTO();
        nonexistentReviewer.setReviewerId(100);

        assertThatThrownBy(() -> rideReviewService.createReview(nonexistentReviewer))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, nonexistentReviewer.getReviewerId()));
    }

    @Test
    void createReview_whenRevieweeDoesNotExist_shouldThrowEntityNotFoundException() {
        final RideReviewCreateDTO nonexistentReviewee = new RideReviewCreateDTO();
        nonexistentReviewee.setRevieweeId(100);

        assertThatThrownBy(() -> rideReviewService.createReview(nonexistentReviewee))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining(String.format(USER_NOT_FOUND_BY_ID, nonexistentReviewee.getReviewerId()));
    }

    @Test
    void getReviewsForReviewee_whenReviewsExist_shouldReturnListOfRideReviewDTOs() {
        final RideReviewDTO rideReviewDTO = new RideReviewDTO();
        rideReviewDTO.setReviewerFirstName(reviewer.getFirstName());
        rideReviewDTO.setReviewerLastName(reviewer.getLastName());
        rideReviewDTO.setRating(rideReview.getRating());
        rideReviewDTO.setComment(rideReview.getComment());

        final Page<RideReviewDTO> result = rideReviewService.getReviewsForReviewee(reviewee.getId(), null,
                null, PageRequest.of(0, 2));
        assertThat(result).anyMatch(rr -> rr.getComment().equals(rideReviewDTO.getComment()));
    }

    @Test
    void getReviewsForReviewee_whenNoReviewsExist_shouldReturnEmptyList() {
        final int revieweeWithNoReviewsId = 100;
        final Page<RideReviewDTO> result = rideReviewService.getReviewsForReviewee(revieweeWithNoReviewsId, null,
                null, PageRequest.of(0, 2));

        assertThat(result).isEmpty();
    }
}