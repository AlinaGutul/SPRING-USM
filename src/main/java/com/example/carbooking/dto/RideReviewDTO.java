package com.example.carbooking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RideReviewDTO {
    @NotBlank(message = REVIEWER_FIRST_NAME_REQUIRED)
    private String reviewerFirstName;

    @NotBlank(message = REVIEWER_LAST_NAME_REQUIRED)
    private String reviewerLastName;

    @Min(value = 0, message = RATING_MIN)
    @Max(value = 5, message = RATING_MAX)
    private float rating;

    @NotBlank(message = COMMENT_REQUIRED)
    private String comment;
}