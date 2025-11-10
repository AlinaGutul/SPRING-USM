package com.example.carbooking.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class UserPendingInfoDTO {
    @NotNull(message = USER_DTO_NOT_NULL)
    private UserDTO userDTO;

    @NotNull(message = RIDE_DTO_NOT_NULL)
    private RideDTO rideDTO;
}
