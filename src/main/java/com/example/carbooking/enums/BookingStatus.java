package com.example.carbooking.enums;

import lombok.Getter;

import static com.example.carbooking.util.constants.ErrorMessages.INVALID_ENUMERATION_STATUS;
import static com.example.carbooking.util.constants.ErrorMessages.NULL_ENUMERATION_STATUS;

@Getter
public enum BookingStatus {
    PENDING(1),
    APPROVED(2),
    REJECTED(3);

    private final int id;

    BookingStatus(int id) {
        this.id = id;
    }

    public static BookingStatus fromId(int id) {
        for (BookingStatus type : BookingStatus.values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("No BookingStatus with id: " + id);
    }

    public static BookingStatus fromString(String status) {
        if (status == null) {
            throw new IllegalArgumentException(NULL_ENUMERATION_STATUS);
        }
        try {
            return BookingStatus.valueOf(status.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format(INVALID_ENUMERATION_STATUS, status));
        }
    }
}
