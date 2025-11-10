package com.example.carbooking.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Getter
@Setter
@ToString
public class RideReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull(message = REVIEWER_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", nullable = false)
    private User reviewer;

    @NotNull(message = REVIEWEE_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewee_id", nullable = false)
    private User reviewee;

    @Min(value = 0, message = RATING_MIN)
    @Max(value = 5, message = RATING_MAX)
    private float rating;

    @NotBlank(message = COMMENT_REQUIRED)
    @Column(length = 1000)
    private String comment;

    public RideReview(User reviewer, User reviewee, float rating, String comment) {
        this.reviewer = reviewer;
        this.reviewee = reviewee;
        this.rating = rating;
        this.comment = comment;
    }

    public RideReview() {
    }
}