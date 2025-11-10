package com.example.carbooking.util.converters;

import com.example.carbooking.enums.RideStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RideStatusConverter implements AttributeConverter<RideStatus, Integer> {

    @Override
    public Integer convertToDatabaseColumn(RideStatus rideStatus) {
        if (rideStatus == null) {
            return null;
        }
        return rideStatus.getId();
    }

    @Override
    public RideStatus convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return RideStatus.fromId(dbData);
    }
}