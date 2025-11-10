package com.example.carbooking.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class RideDTO {
    @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO)
    private int id;

    @Future(message = RIDE_DATE_FUTURE)
    private LocalDateTime dateOfTheRide;

    @NotBlank(message = DESTINATION_FROM_REQUIRED)
    private String destinationFrom;

    @NotBlank(message = DESTINATION_TO_REQUIRED)
    private String destinationTo;

    @Min(value = 1, message = AVAILABLE_SEATS_MIN)
    private int availableSeats;
}