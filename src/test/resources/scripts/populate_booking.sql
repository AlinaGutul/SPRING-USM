ALTER TABLE ride DROP CONSTRAINT IF EXISTS CONSTRAINT_26;

INSERT INTO "user" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id)
VALUES
    ('Driver', 'Test', '1980-05-20', 'driver1@example.com', '1234567890', 'password1', 2),
    ('Passenger', 'Example', '1995-06-15', 'passenger1@example.com', '0987654321', 'password2', 1),
    ('Passenger2', 'Example2', '1995-06-15', 'passenger2@example.com', '0987654320', 'password3', 1);


INSERT INTO ride (date_of_the_ride, destination_from, destination_to, available_seats, owner_id, ride_status_id)
VALUES
    ('2050-12-01 08:00:00', 'City A', 'City B', 3, 1, 1),
    ('2050-12-01 08:00:00', 'City C', 'City D', 0, 1, 1);

INSERT INTO booking (booking_status_id, ride_id, passenger_id)
VALUES
    (2, 1, 2),
    (1, 2, 2),
    (1, 2, 2),
    (1, 1, 3);