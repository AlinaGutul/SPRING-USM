package com.example.carbooking.services;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.RideFullInfoDTO;
import com.example.carbooking.dto.UserDTO;
import com.example.carbooking.enums.RideStatus;
import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.Ride;
import com.example.carbooking.models.User;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import com.example.carbooking.repositories.jpa.JpaRideRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.specifications.RideSpecificationBuilder;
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
public class RideService {
    private final JpaRideRepository jpaRideRepository;
    private final JpaUserRepository jpaUserRepository;
    private final JpaDriverInfoRepository jpaDriverInfoRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public RideService(JpaRideRepository jpaRideRepository, JpaUserRepository jpaUserRepository,
                       JpaDriverInfoRepository jpaDriverInfoRepository, ModelMapper modelMapper) {
        this.jpaRideRepository = jpaRideRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
        this.modelMapper = modelMapper;
    }

    public RideDTO createRide(RideDTO rideDTO, int userId){
        User user = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));

        if (user.getUserType() != UserType.DRIVER) {
            throw new ActionNotAllowedException(String.format(USER_IS_NOT_A_DRIVER, userId));
        }

        Ride ride = new Ride(rideDTO.getDateOfTheRide(), rideDTO.getDestinationFrom(),
                rideDTO.getDestinationTo(), rideDTO.getAvailableSeats(), user);

        Ride createdRide = jpaRideRepository.save(ride);
        return modelMapper.map(createdRide, RideDTO.class);
    }

    public void deleteRide(int rideId){
        jpaRideRepository.deleteById(rideId);
    }

    public RideDTO updateRide(RideDTO rideDTO){
        Ride ride = jpaRideRepository.findById(rideDTO.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideDTO.getId())));
        ride.setDateOfTheRide(rideDTO.getDateOfTheRide());
        ride.setDestinationFrom(rideDTO.getDestinationFrom());
        ride.setDestinationTo(rideDTO.getDestinationTo());
        ride.setAvailableSeats(rideDTO.getAvailableSeats());
        jpaRideRepository.save(ride);
        return rideDTO;
    }
    public void updateRideStatus(int rideId, String status){
        RideStatus rideStatus = RideStatus.fromString(status);
        Ride ride = jpaRideRepository.findById(rideId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideId)));
        ride.setRideStatus(rideStatus);
        jpaRideRepository.save(ride);
    }

    @Transactional(readOnly = true)
    public Page<RideDTO> getCreatedRides(int userId, String destinationFrom, String destinationTo,
                                         LocalDateTime minDate, LocalDateTime maxDate, Pageable pageable) {

        Specification<Ride> spec = new RideSpecificationBuilder()
                .apply(RideSpecificationBuilder::withOwnerId, userId)
                .apply(RideSpecificationBuilder::withDestinationFrom, destinationFrom)
                .apply(RideSpecificationBuilder::withDestinationTo, destinationTo)
                .apply(RideSpecificationBuilder::withDateAfter, minDate)
                .apply(RideSpecificationBuilder::withDateBefore, maxDate)
                .build();

        return jpaRideRepository.findAll(spec, pageable)
                .map(ride -> modelMapper.map(ride, RideDTO.class));
    }

    @Transactional(readOnly = true)
    public Page<RideDTO> getAvailableRides(int userId, Integer nrOfSeats, String destinationFrom, String destinationTo,
                                           LocalDateTime minDate, LocalDateTime maxDate, Pageable pageable){

        Specification<Ride> spec = new RideSpecificationBuilder()
                .negate(RideSpecificationBuilder::withOwnerId, userId)
                .apply(RideSpecificationBuilder::withRideStatus, RideStatus.UPCOMING)
                .apply(RideSpecificationBuilder::withNrOfSeatsGreaterThan, 0)
                .apply(RideSpecificationBuilder::withNrOfSeats, nrOfSeats)
                .apply(RideSpecificationBuilder::withDestinationFrom, destinationFrom)
                .apply(RideSpecificationBuilder::withDestinationTo, destinationTo)
                .apply(RideSpecificationBuilder::withDateAfter, minDate)
                .apply(RideSpecificationBuilder::withDateBefore, maxDate)
                .build();

        return jpaRideRepository.findAll(spec, pageable)
                .map(ride -> modelMapper.map(ride, RideDTO.class));
    }

    @Transactional(readOnly = true)
    public RideFullInfoDTO getFullRideInfo(int rideId){
        Ride ride = jpaRideRepository.findById(rideId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(RIDE_NOT_FOUND_BY_ID, rideId)));
        DriverInfo driverInfo = jpaDriverInfoRepository.findById(ride.getOwner().getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, ride.getOwner().getId())));

        return getRideFullInfoDTO(ride, driverInfo);
    }

    private RideFullInfoDTO getRideFullInfoDTO(Ride ride, DriverInfo driverInfo) {
        RideFullInfoDTO rideFullInfoDTO = modelMapper.map(ride, RideFullInfoDTO.class);
        rideFullInfoDTO.setOwnerDTO(modelMapper.map(ride.getOwner(), UserDTO.class));
        rideFullInfoDTO.setDriverInfoDTO(modelMapper.map(driverInfo, DriverInfoDTO.class));
        return rideFullInfoDTO;
    }
}