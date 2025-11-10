package com.example.carbooking.models;

import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.Objects;

import static com.example.carbooking.util.constants.ErrorMessages.RIDE_IS_FULL;
import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Getter
@Setter
@ToString
public class Ride {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Future(message = RIDE_DATE_FUTURE)
    private LocalDateTime dateOfTheRide;

    @NotBlank(message = DESTINATION_FROM_REQUIRED)
    private String destinationFrom;

    @NotBlank(message = DESTINATION_TO_REQUIRED)
    private String destinationTo;

    @Min(value = 1, message = AVAILABLE_SEATS_MIN)
    private int availableSeats;

    @NotNull(message = OWNER_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @NotNull(message = RIDE_STATUS_NOT_NULL)
    @Column(name = "ride_status_id", nullable = false)
    private RideStatus rideStatus;

    public Ride(LocalDateTime dateOfTheRide, String destinationFrom, String destinationTo, int availableSeats, User owner) {
        this.rideStatus = RideStatus.UPCOMING;
        this.dateOfTheRide = dateOfTheRide;
        this.destinationFrom = destinationFrom;
        this.destinationTo = destinationTo;
        this.availableSeats = availableSeats;
        this.owner = owner;
    }

    public Ride() {
        this.rideStatus = RideStatus.UPCOMING;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Ride ride = (Ride) o;
        return Objects.equals(destinationFrom, ride.destinationFrom)
                && Objects.equals(destinationTo, ride.destinationTo)
                && Objects.equals(owner, ride.owner);
    }

    @Override
    public int hashCode() {
        return Objects.hash(destinationFrom, destinationTo, owner);
    }

    public void bookASingleSeat(){
        if (availableSeats <= 0) {
            throw new ActionNotAllowedException(String.format(RIDE_IS_FULL, id));
        }
        availableSeats--;
    }

    public void unbookASingleSeat(){
        availableSeats ++;
    }
}