package com.example.carbooking.services;

import com.example.carbooking.dto.DriverInfoDTO;
import com.example.carbooking.dto.UserDTO;
import com.example.carbooking.dto.UserFullInfoDTO;
import com.example.carbooking.models.DriverInfo;
import com.example.carbooking.models.User;
import com.example.carbooking.models.Vehicle;
import com.example.carbooking.repositories.jpa.JpaDriverInfoRepository;
import com.example.carbooking.repositories.jpa.JpaUserRepository;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import com.example.carbooking.util.validators.DriverInfoValidator;
import com.example.carbooking.util.validators.UserValidator;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_EMAIL;
import static com.example.carbooking.util.constants.ErrorMessages.USER_NOT_FOUND_BY_ID;

@Service
@Transactional
public class UserService {
    private final JpaUserRepository jpaUserRepository;
    private final JpaDriverInfoRepository jpaDriverInfoRepository;
    private final ModelMapper modelMapper;
    private final List<UserValidator> userValidators;
    private final List<DriverInfoValidator> driverInfoValidators;


    @Autowired
    public UserService(JpaUserRepository jpaUserRepository, JpaDriverInfoRepository jpaDriverInfoRepository, ModelMapper modelMapper, List<UserValidator> userValidators, List<DriverInfoValidator> driverInfoValidators) {
        this.jpaUserRepository = jpaUserRepository;
        this.jpaDriverInfoRepository = jpaDriverInfoRepository;
        this.modelMapper = modelMapper;
        this.userValidators = userValidators;
        this.driverInfoValidators = driverInfoValidators;
    }

    public UserFullInfoDTO createUser(UserFullInfoDTO userFullInfoDTO){
        applyUserValidatorsOnCreate(userFullInfoDTO);

        User user = new User(userFullInfoDTO.getFirstName(), userFullInfoDTO.getLastName(),
                            userFullInfoDTO.getDateOfBirth(), userFullInfoDTO.getEmail(),
                            userFullInfoDTO.getPhoneNumber(), userFullInfoDTO.getPassword());

        User createdUser = jpaUserRepository.save(user);
        return modelMapper.map(createdUser, UserFullInfoDTO.class);
    }

    public void deleteUser(int userId){
        jpaDriverInfoRepository.deleteById(userId);
        jpaUserRepository.deleteById(userId);
    }

    public UserFullInfoDTO updateUser(int userId, UserFullInfoDTO userFullInfoDTO){
        applyUserValidatorsOnUpdate(userFullInfoDTO, userId);

        User userToUpdate = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));
        userToUpdate.setFirstName(userFullInfoDTO.getFirstName());
        userToUpdate.setLastName(userFullInfoDTO.getLastName());
        userToUpdate.setDateOfBirth(userFullInfoDTO.getDateOfBirth());
        userToUpdate.setEmail(userFullInfoDTO.getEmail());
        userToUpdate.setPhoneNumber(userFullInfoDTO.getPhoneNumber());
        userToUpdate.setPassword(userFullInfoDTO.getPassword());
        jpaUserRepository.save(userToUpdate);
        return userFullInfoDTO;
    }

    public void upgradeToDriver(int userId, DriverInfoDTO driverInfoDTO){
        applyDriverValidatorsOnUpdate(driverInfoDTO, userId);

        User user = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));
        user.changeUserRoleToDriver();

        jpaUserRepository.save(user);
        Vehicle vehicle = new Vehicle();
        vehicle.setId(driverInfoDTO.getVehicleDTO().getId());
        vehicle.setModel(driverInfoDTO.getVehicleDTO().getModel());
        vehicle.setVendor(driverInfoDTO.getVehicleDTO().getVendor());

        DriverInfo driverInfo = new DriverInfo();
        driverInfo.setDriver(user);
        driverInfo.setYearsOfExperience(driverInfoDTO.getYearsOfExperience());
        driverInfo.setRegistrationNumber(driverInfoDTO.getRegistrationNumber());
        driverInfo.setVehicle(vehicle);

        jpaDriverInfoRepository.save(driverInfo);
    }

    public void downgradeToUser(int userId){
        User user = jpaUserRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));
        user.changeDriverRoleToUser();
        jpaUserRepository.save(user);
        jpaDriverInfoRepository.deleteById(userId);
    }

    @Transactional(readOnly = true)
    public UserDTO getUserById(int userId){
        return jpaUserRepository.findById(userId)
                .map(user -> modelMapper.map(user, UserDTO.class))
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_ID, userId)));
    }

    @Transactional(readOnly = true)
    public UserDTO getUserByEmail(String email){
        return jpaUserRepository.findByEmail(email)
                .map(user -> modelMapper.map(user, UserDTO.class))
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND_BY_EMAIL, email)));
    }

    private void applyUserValidatorsOnCreate(UserFullInfoDTO user){
        userValidators.forEach(userValidator -> userValidator.onCreate(user));
    }

    private void applyUserValidatorsOnUpdate(UserFullInfoDTO user, int userId){
        userValidators.forEach(userValidator -> userValidator.onUpdate(user, userId));
    }

    private void applyDriverValidatorsOnUpdate(DriverInfoDTO driverInfo, int userId){
        driverInfoValidators.forEach(driverInfoValidator -> driverInfoValidator.onUpdate(driverInfo, userId));
    }
}