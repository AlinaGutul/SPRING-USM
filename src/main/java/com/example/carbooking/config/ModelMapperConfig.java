package com.example.carbooking.config;

import com.example.carbooking.dto.BookingDTO;
import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.RideDTO;
import com.example.carbooking.dto.UserPendingInfoDTO;
import com.example.carbooking.models.Booking;
import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.Ride;
import jakarta.annotation.PostConstruct;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    private final ModelMapper modelMapper;

    @Autowired
    public ModelMapperConfig(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @PostConstruct
    void addRideDtoMapping() {
        modelMapper.typeMap(RideDTO.class, Ride.class).addMappings(mapper -> mapper.skip(Ride::setId));
    }

    @PostConstruct
    void addDriverInfoDtoMapping() {
        modelMapper.typeMap(DriverInfo.class, DriverInfoDTO.class)
                .addMappings(mapper -> mapper.map(DriverInfo::getVehicle, DriverInfoDTO::setVehicleDTO));
    }

    @PostConstruct
    void addBookingDtoMapping() {
        modelMapper.typeMap(Booking.class, BookingDTO.class).addMappings(mapper -> {
            mapper.map(Booking::getBookingStatus, BookingDTO::setBookingStatus);
            mapper.map(src -> src.getRide().getId(), BookingDTO::setRideId);
            mapper.map(src -> src.getPassenger().getId(), BookingDTO::setUserId);
        });
    }

    @PostConstruct
    void addUserPendingInfoDtoMapping() {
        modelMapper.typeMap(Booking.class, UserPendingInfoDTO.class).addMappings(mapper -> {
            mapper.map(Booking::getPassenger, UserPendingInfoDTO::setUserDTO);
            mapper.map(Booking::getRide, UserPendingInfoDTO::setRideDTO);
        });
    }
}