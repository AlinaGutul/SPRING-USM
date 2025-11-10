ALTER TABLE ride DROP CONSTRAINT IF EXISTS CONSTRAINT_26;

INSERT INTO "user" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id) VALUES
('User1', 'Test', '1990-01-01', 'user1@example.com', '069889080', 'Password1', 1),
('Driver1', 'Test', '1985-05-20', 'driver1@example.com', '098893764', 'Password2', 2),
('User2', 'Test', '1990-01-01', 'user2@example.com', '069880000', 'Password3', 1),
('Driver2', 'Test', '1985-05-20', 'driver2@example.com', '089776542', 'Password2', 2);


INSERT INTO vehicle (vendor, model)
VALUES
    ('Toyota', 'Corolla');

INSERT INTO driver_info (id, years_of_experience, registration_number, vehicle_id)
VALUES
    (2, 5, 'ABC123', 1);

INSERT INTO ride (date_of_the_ride, destination_from, destination_to, available_seats, owner_id, ride_status_id)
VALUES
    ('2050-12-01 10:00:00', 'City A', 'City B', 3, 2, 1),
    ('2050-12-01 10:00:00', 'City C', 'City D', 0, 1, 1);

INSERT INTO booking (booking_status_id, ride_id, passenger_id)
VALUES
    (1, 1, 1),
    (2, 2, 1);