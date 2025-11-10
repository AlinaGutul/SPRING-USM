package com.example.carbooking.util.converters;

import com.example.carbooking.enums.UserType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class UserTypeConverter implements AttributeConverter<UserType, Integer> {

    @Override
    public Integer convertToDatabaseColumn(UserType userType) {
        if (userType == null) {
            return null;
        }
        return userType.getId();
    }

    @Override
    public UserType convertToEntityAttribute(Integer dbData) {
        if (dbData == null) {
            return null;
        }
        return UserType.fromId(dbData);
    }
}