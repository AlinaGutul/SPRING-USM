ALTER TABLE ride DROP CONSTRAINT IF EXISTS CONSTRAINT_26;

INSERT INTO "user" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id)
VALUES
    ('Owner', 'Test', '1980-05-20', 'owner@example.com', '089776582', 'Password1', 2),
    ('Passenger', 'Example', '1995-06-15', 'passenger@example.com', '072983746', 'Password2', 1),
    ('Owner2', 'Test', '1980-05-20', 'owner2@example.com', '069447512', 'Password1', 2);

INSERT INTO ride (date_of_the_ride, destination_from, destination_to, available_seats, owner_id, ride_status_id)
VALUES
    ('2050-12-01 00:00:00', 'City A', 'City B', 3, 1, 1),
    ('2050-12-01 00:00:00', 'City C', 'City D', 3, 2, 1),
    ('2050-12-01 00:00:00', 'City E', 'City F', 3, 1, 1),
    ('2050-12-01 00:00:00', 'City G', 'City K', 3, 3, 1),
    ('2050-12-01 00:00:00', 'City L', 'City M', 0, 1, 1);

INSERT INTO vehicle (vendor, model)
VALUES
    ('Toyota', 'Corolla');

INSERT INTO driver_info (id, years_of_experience, registration_number, vehicle_id)
VALUES
    (1, 5, 'ABC123', 1);

INSERT INTO booking (booking_status_id, ride_id, passenger_id)
VALUES
    (1, 1, 2);