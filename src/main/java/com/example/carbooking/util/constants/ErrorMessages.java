package com.example.carbooking.util.constants;

public class ErrorMessages {
    public static final String USER_NOT_FOUND_BY_ID = "User with id: [%d] not found";
    public static final String USER_IS_NOT_A_DRIVER ="User with id: [%d] is not a driver";
    public static final String USER_NOT_FOUND_BY_EMAIL = "User with email:[%s] not found";
    public static final String DRIVER_CANNOT_CHANGE_TO_DRIVER = "Driver with id: [%d] is already a driver";
    public static final String USER_CANNOT_CHANGE_TO_USER = "User with id: [%d] is already a user";
    public static final String DRIVER_INFO_NOT_FOUND_BY_ID = "Driver info with id: [%d] not found";
    public static final String RIDE_NOT_FOUND_BY_ID = "Ride with id: [%d] not found";
    public static final String RIDE_IS_FULL = "Ride with id: [%d] has no available seats";
    public static final String BOOKING_RULES_VIOLATION = "Driver with id: [%d] can not book his own created ride";
    public static final String VEHICLE_NOT_FOUND_BY_MODEL_AND_VENDOR = "Vehicle with model: [%s] and vendor: [%s] not found";
    public static final String BOOKING_NOT_FOUND = "Booking with ride id: [%d] and passenger id: [%d] not found";
    public static final String INVALID_ENUMERATION_STATUS = "Invalid status: [%s]";
    public static final String NULL_ENUMERATION_STATUS = "Status cannot be null";
    public static final String INVALID_PARAMETERS = "Request contains invalid parameters";
    public static final String UNSUPPORTED_HTTP_METHOD = "Unsupported HTTP method: [%s]";
}
