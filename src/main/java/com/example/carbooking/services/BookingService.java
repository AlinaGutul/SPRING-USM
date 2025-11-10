package com.example.carbooking.services;

import com.example.carbooking.dto.BookingDTO;
import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.UserPendingInfoDTO;
import com.example.carbooking.enums.BookingStatus;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.models.Booking;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.jpa.JpaBookingRepository;
import com.example.carbooking.repositories.jpa.JpaRideRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.specifications.BookingSpecificationBuilder;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.example.carbooking.util.constants.ErrorMessages.*;

@Service
@Transactional
public class BookingService {
    private final JpaBookingRepository jpaBookingRepository;
    private final JpaRideRepository jpaRideRepository;
    private final JpaUserRepository jpaUserRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public BookingService(JpaBookingRepository jpaBookingRepository, JpaRideRepository jpaRideRepository, JpaUserRepository jpaUserRepository, ModelMapper modelMapper) {
        this.jpaBookingRepository = jpaBookingRepository;
        this.jpaRideRepository = jpaRideRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.modelMapper = modelMapper;
    }

    public BookingDTO updateBookingStatus(int rideId, int passengerId, String status) {
        BookingStatus bookingStatus = BookingStatus.fromString(status);
        Booking booking = jpaBookingRepository.findByRideIdAndPassengerId(rideId, passengerId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(BOOKING_NOT_FOUND, rideId, passengerId)));

        booking.setBookingStatus(bookingStatus);
        return modelMapper.map(booking, BookingDTO.class);
    }

    public BookingDTO bookRide(int rideId, int passengerId) {
        Ride ride = jpaRideRepository.findById(rideId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideId)));
        User passenger = jpaUserRepository.findById(passengerId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, passengerId)));

        if (passengerId == ride.getOwner().getId()) {
            throw new ActionNotAllowedException(String.format(BOOKING_RULES_VIOLATION, passengerId));
        }

        if (ride.getAvailableSeats() <= 0) {
            throw new ActionNotAllowedException(String.format(RIDE_IS_FULL, ride.getId()));
        }

        ride.bookASingleSeat();
        Booking booking = new Booking(ride, passenger);
        jpaBookingRepository.save(booking);

        return modelMapper.map(booking, BookingDTO.class);
    }

    public void unsubscribeFromRide(int rideId, int passengerId) {
        Booking booking = jpaBookingRepository.findByRideIdAndPassengerId(rideId, passengerId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(BOOKING_NOT_FOUND, rideId, passengerId)));
        booking.getRide().unbookASingleSeat();
        jpaBookingRepository.deleteById(booking.getId());
    }

    @Transactional(readOnly = true)
    public Page<UserPendingInfoDTO> getPendingPassengers(int rideId, String destinationFrom, String destinationTo,
                                                         LocalDateTime minDate, LocalDateTime maxDate, Pageable pageable) {

        Specification<Booking> spec = new BookingSpecificationBuilder()
                .apply(BookingSpecificationBuilder::withRideId, rideId)
                .apply(BookingSpecificationBuilder::withBookingStatus, BookingStatus.PENDING)
                .apply(BookingSpecificationBuilder::withDestinationFrom, destinationFrom)
                .apply(BookingSpecificationBuilder::withDestinationTo, destinationTo)
                .apply(BookingSpecificationBuilder::withDateAfter, minDate)
                .apply(BookingSpecificationBuilder::withDateBefore, maxDate)
                .build();

        return jpaBookingRepository.findAll(spec, pageable)
                .map(booking -> modelMapper.map(booking, UserPendingInfoDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<RideDTO> getBookedRides(int passengerId, String destinationFrom, String destinationTo,
                                        LocalDateTime minDate, LocalDateTime maxDate, Pageable pageable) {
        Specification<Booking> spec = new BookingSpecificationBuilder()
                .apply(BookingSpecificationBuilder::withPassengerId, passengerId)
                .apply(BookingSpecificationBuilder::withBookingStatus, BookingStatus.APPROVED)
                .apply(BookingSpecificationBuilder::withRideStatus, RideStatus.UPCOMING)
                .apply(BookingSpecificationBuilder::withDestinationFrom, destinationFrom)
                .apply(BookingSpecificationBuilder::withDestinationTo, destinationTo)
                .apply(BookingSpecificationBuilder::withDateAfter, minDate)
                .apply(BookingSpecificationBuilder::withDateBefore, maxDate)
                .build();

        return jpaBookingRepository.findAll(spec, pageable)
                .map(booking -> modelMapper.map(booking.getRide(), RideDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<RideDTO> getPendingRides(int passengerId, String destinationFrom, String destinationTo,
                                         LocalDateTime minDate, LocalDateTime maxDate, Pageable pageable) {

        Specification<Booking> spec = new BookingSpecificationBuilder()
                .apply(BookingSpecificationBuilder::withPassengerId, passengerId)
                .apply(BookingSpecificationBuilder::withBookingStatus, BookingStatus.PENDING)
                .apply(BookingSpecificationBuilder::withRideStatus, RideStatus.UPCOMING)
                .apply(BookingSpecificationBuilder::withDestinationFrom, destinationFrom)
                .apply(BookingSpecificationBuilder::withDestinationTo, destinationTo)
                .apply(BookingSpecificationBuilder::withDateAfter, minDate)
                .apply(BookingSpecificationBuilder::withDateBefore, maxDate)
                .build();

        return jpaBookingRepository.findAll(spec, pageable)
                .map(booking -> modelMapper.map(booking.getRide(), RideDTO.class));
    }
}