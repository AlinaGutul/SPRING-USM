package com.example.carbooking.models;

import com.example.carbooking.enums.BookingStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Objects;

import static com.example.carbooking.util.constants.ValidationMessages.*;

@Entity
@Getter
@Setter
@ToString
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull(message = BOOKING_STATUS_NOT_NULL)
    @Column(name = "booking_status_id", nullable = false)
    private BookingStatus bookingStatus;

    @NotNull(message = RIDE_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ride_id", nullable = false)
    private Ride ride;

    @NotNull(message = PASSENGER_NOT_NULL)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "passenger_id", nullable = false)
    private User passenger;

    public Booking(Ride ride, User passenger) {
        bookingStatus = BookingStatus.PENDING;
        this.ride = ride;
        this.passenger = passenger;
    }

    public Booking() {
        bookingStatus = BookingStatus.PENDING;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Booking booking = (Booking) o;
        return Objects.equals(ride, booking.ride) && Objects.equals(passenger, booking.passenger);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ride, passenger);
    }
}