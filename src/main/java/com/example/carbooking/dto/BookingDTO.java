package com.example.carbooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BookingDTO {
    @Min(value = 1, message = USER_ID_GREATER_THAN_ZERO)
    private int userId;

    @Min(value = 1, message = RIDE_ID_GREATER_THAN_ZERO)
    private int rideId;

    @NotBlank(message = STATUS_NOT_BLANK)
    private String bookingStatus;
}
