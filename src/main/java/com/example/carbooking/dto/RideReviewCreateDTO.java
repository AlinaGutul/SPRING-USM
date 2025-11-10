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
public class RideReviewCreateDTO {
    @Min(value = 1, message = REVIEWER_ID_GREATER_THAN_ZERO)
    private int reviewerId;

    @Min(value = 1, message = REVIEWEE_ID_GREATER_THAN_ZERO)
    private int revieweeId;

    @Min(value = 0, message = RATING_MIN)
    @Max(value = 5, message = RATING_MAX)
    private float rating;

    @NotBlank(message = COMMENT_REQUIRED)
    private String comment;
}
