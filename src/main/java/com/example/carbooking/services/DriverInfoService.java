package com.example.carbooking.services;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.User;
import com.example.carbooking.models.Vehicle;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.repositories.jpa.JpaVehicleRepository;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import com.example.carbooking.util.validators.DriverInfoValidator;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.example.carbooking.util.constants.ErrorMessages.*;

@Service
@Transactional
public class DriverInfoService {
    private final JpaDriverInfoRepository jpaDriverInfoRepository;
    private final JpaUserRepository jpaUserRepository;
    private final JpaVehicleRepository jpaVehicleRepository;
    private final ModelMapper modelMapper;
    private final List<DriverInfoValidator> driverInfoValidators;

    @Autowired
    public DriverInfoService(JpaDriverInfoRepository jpaDriverInfoRepository, JpaUserRepository jpaUserRepository,
                             JpaVehicleRepository jpaVehicleRepository, ModelMapper modelMapper,
                             List<DriverInfoValidator> driverInfoValidators) {
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
        this.jpaUserRepository = jpaUserRepository;
        this.jpaVehicleRepository = jpaVehicleRepository;
        this.modelMapper = modelMapper;
        this.driverInfoValidators = driverInfoValidators;
    }

    public void createDriverInfo(int userId, DriverInfoDTO driverInfoDTO){
        applyDriverValidatorsOnUpdate(driverInfoDTO, userId);

        User user = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));
        Vehicle vehicle = jpaVehicleRepository
                .findByModelAndVendor(driverInfoDTO.getVehicleDTO().getModel(), driverInfoDTO.getVehicleDTO().getVendor())
                .orElseThrow(() -> new EntityNotFoundException(String.format(VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR,
                        driverInfoDTO.getVehicleDTO().getModel(), driverInfoDTO.getVehicleDTO().getVendor())));

        DriverInfo driverInfo = new DriverInfo();
        driverInfo.setDriver(user);
        driverInfo.setYearsOfExperience(driverInfoDTO.getYearsOfExperience());
        driverInfo.setRegistrationNumber(driverInfoDTO.getRegistrationNumber());
        driverInfo.setVehicle(vehicle);

        jpaDriverInfoRepository.save(driverInfo);
    }

    @Transactional(readOnly = true)
    public DriverInfoDTO getDriverInfoById(int userId){
        return jpaDriverInfoRepository
                .findById(userId)
                .map(di -> modelMapper.map(di, DriverInfoDTO.class))
                .orElseThrow(() -> new EntityNotFoundException(String.format(DRIVER_INFO_NOT_FOUND_BY_ID, userId)));
    }

    private void applyDriverValidatorsOnUpdate(DriverInfoDTO driverInfo, int userId){
        driverInfoValidators.forEach(driverInfoValidator -> driverInfoValidator.onUpdate(driverInfo, userId));
    }
}