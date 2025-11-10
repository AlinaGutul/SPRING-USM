INSERT INTO vehicle (vendor, model)
VALUES
    ('Toyota', 'Camry');

INSERT INTO "user" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id)
VALUES
    ('User', 'Test', '1980-05-20', 'owner1@example.com', '1234567890', 'password1', 2),
    ('User2', 'Test', '1980-05-21', 'owner2@example.com', '1234568890', 'password2', 2);

INSERT INTO driver_info (id, years_of_experience, registration_number, vehicle_id)
VALUES
    (2, 1, 'ABC123', 1);
