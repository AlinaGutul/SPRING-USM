package com.example.carbooking.enums;

import lombok.Getter;

import static com.example.carbooking.util.constants.ErrorMessages.INVALID_ENUMERATION_STATUS;
import static com.example.carbooking.util.constants.ErrorMessages.NULL_ENUMERATION_STATUS;

@Getter
public enum RideStatus {
    UPCOMING(1),
    ONGOING(2),
    COMPLETED(3);

    private final int id;

    RideStatus(int id) {
        this.id = id;
    }

    public static RideStatus fromId(int id) {
        for (RideStatus type : RideStatus.values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("No RideStatus with id: " + id);
    }

    public static RideStatus fromString(String status) {
        if (status == null) {
            throw new IllegalArgumentException(NULL_ENUMERATION_STATUS);
        }
        try {
            return RideStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format(INVALID_ENUMERATION_STATUS, status));
        }
    }
}
