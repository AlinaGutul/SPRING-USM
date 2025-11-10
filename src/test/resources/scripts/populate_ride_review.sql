INSERT INTO "user" (first_name, last_name, date_of_birth, email, phone_number, password, user_type_id)
VALUES
    ('User1', 'Reviewer', '1990-01-01', 'reviewer1@example.com', '068559213', 'Password1', 1),
    ('User2', 'Reviewee', '1991-02-01', 'reviewee1@example.com', '076443245', 'Password2', 2),
    ('User3', 'Reviewee', '1991-02-01', 'reviewee3@example.com', '098768765', 'Password2', 1);


INSERT INTO ride_review (reviewer_id, reviewee_id, rating, comment)
VALUES
    (1, 2, 4.5, 'Great ride, very friendly!'),
    (2, 1, 4.5, 'Nice'),
    (3, 2, 4.1, 'Magnificent');