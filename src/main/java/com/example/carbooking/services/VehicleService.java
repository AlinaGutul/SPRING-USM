package com.example.carbooking.services;

import com.example.carbooking.dto.VehicleDTO;
import com.example.carbooking.models.Vehicle;
import com.example.carbooking.repositories.jpa.JpaVehicleRepository;
import com.example.carbooking.specifications.VehicleSpecificationBuilder;
import com.example.carbooking.util.exceptions.EntityNotFoundException;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.example.carbooking.util.constants.ErrorMessages.VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR;

@Service
@Transactional(readOnly = true)
public class VehicleService {
    private final JpaVehicleRepository jpaVehicleRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public VehicleService(JpaVehicleRepository jpaVehicleRepository, ModelMapper modelMapper) {
        this.jpaVehicleRepository = jpaVehicleRepository;
        this.modelMapper = modelMapper;
    }

    public Page<String> getAllUniqueVendors(Pageable pageable) {
        return jpaVehicleRepository.findAllUniqueVendors(pageable);
    }

    public Page<String> getAllModelsForVendors(String vendor, Pageable pageable){

        Specification<Vehicle> spec = new VehicleSpecificationBuilder()
                .apply(VehicleSpecificationBuilder::withVendor, vendor)
                .build();

        return jpaVehicleRepository.findAll(spec, pageable)
                .map(Vehicle::getModel);
    }

    public VehicleDTO findMatchingVehicle(String model, String vendor){
        return jpaVehicleRepository.findByModelAndVendor(model, vendor)
                .map(vehicle -> modelMapper.map(vehicle, VehicleDTO.class))
                .orElseThrow(() -> new EntityNotFoundException(String.format(VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR, model, vendor)));
    }
}
