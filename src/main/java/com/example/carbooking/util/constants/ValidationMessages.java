package com.example.carbooking.util.constants;

public class ValidationMessages {

    public static final String USER_ID_GREATER_THAN_ZERO = "User ID must be greater than 0";
    public static final String RIDE_ID_GREATER_THAN_ZERO = "Ride ID must be greater than 0";
    public static final String VEHICLE_ID_GREATER_THAN_ZERO = "Vehicle ID must be greater than 0";
    public static final String REVIEWEE_ID_GREATER_THAN_ZERO = "Reviewee ID must be greater than 0";
    public static final String REVIEWER_ID_GREATER_THAN_ZERO = "Reviewer ID must be greater than 0";

    public static final String STATUS_NOT_BLANK = "Status cannot be blank";
    public static final String COMMENT_REQUIRED = "Comment is required";

    public static final String FIRST_NAME_REQUIRED = "First name is required";
    public static final String LAST_NAME_REQUIRED = "Last name is required";
    public static final String DATE_OF_BIRTH_PAST = "Date of birth must be a past date";
    public static final String EMAIL_FORMAT_INVALID = "Email must be in a valid format";
    public static final String EMAIL_UNIQUE_REQUIRED = "Email already used. It must be unique";
    public static final String PASSWORD_FORMAT_INVALID = "Password must contain at least 8 characters, including one uppercase letter, one lowercase letter, and one number";
    public static final String PHONE_NUMBER_FORMAT_INVALID = "Invalid phone number format. Must be 9 digits starting with 0";
    public static final String PHONE_NUMBER_UNIQUE_REQUIRED = "Phone number already used. It must be unique";
    public static final String USER_TYPE_REQUIRED = "User type must not be null";

    public static final String RIDE_DATE_FUTURE = "The ride date must be in the future";
    public static final String DESTINATION_FROM_REQUIRED = "The starting destination is required";
    public static final String DESTINATION_TO_REQUIRED = "The ending destination is required";
    public static final String AVAILABLE_SEATS_MIN = "The number of available seats must be greater or equal to 1";
    public static final String RIDE_NOT_NULL = "Ride cannot be null";
    public static final String RIDE_STATUS_NOT_NULL = "Ride status cannot be null";
    public static final String OWNER_NOT_NULL = "Owner must not be null";

    public static final String VENDOR_NAME_REQUIRED = "Vendor name is required";
    public static final String MODEL_NAME_REQUIRED = "Model name is required";
    public static final String VEHICLE_NOT_NULL = "Vehicle cannot be null";

    public static final String DRIVER_NOT_NULL = "Driver cannot be null";
    public static final String DRIVER_INFO_NOT_NULL = "Driver info cannot be null";
    public static final String YEARS_OF_EXPERIENCE_MIN = "Years of experience must be greater or equal to 1";
    public static final String REGISTRATION_NUMBER_REQUIRED = "Registration number is required";
    public static final String REGISTRATION_UNIQUE_REQUIRED = "Registration number already used. It must be unique";

    public static final String BOOKING_STATUS_NOT_NULL = "Booking status cannot be null";
    public static final String PASSENGER_NOT_NULL = "Passenger cannot be null";

    public static final String REVIEWER_NOT_NULL = "Reviewer cannot be null";
    public static final String REVIEWEE_NOT_NULL = "Reviewee cannot be null";
    public static final String RATING_MIN = "Rating must be at least 0";
    public static final String RATING_MAX = "Rating must not exceed 5";
    public static final String REVIEWER_FIRST_NAME_REQUIRED = "Reviewer first name is required";
    public static final String REVIEWER_LAST_NAME_REQUIRED = "Reviewer last name is required";

    public static final String USER_DTO_NOT_NULL = "UserDTO must not be null";
    public static final String RIDE_DTO_NOT_NULL = "RideDTO must not be null";
}
