package com.example.carbooking.enums;

import lombok.Getter;

@Getter
public enum UserType {
    PASSENGER(1),
    DRIVER(2);

    private final int id;

    UserType(int id) {
        this.id = id;
    }

    public static UserType fromId(int id) {
        for (UserType type : UserType.values()) {
            if (type.getId() == id) {
                return type;
            }
        }
        throw new IllegalArgumentException("No UserType with id: " + id);
    }
}
