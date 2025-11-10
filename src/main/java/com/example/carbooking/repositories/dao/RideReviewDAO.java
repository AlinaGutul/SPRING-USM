package com.example.carbooking.repositories.dao;

import com.example.carbooking.models.RideReview;
import com.example.carbooking.repositories.RideReviewRepository;
import com.example.carbooking.util.DatabaseUtils;
import com.example.carbooking.util.mappers.Mapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.util.List;

@Repository
public class RideReviewDAO implements RideReviewRepository {

    private final DatabaseUtils databaseUtils;
    private final Mapper<ResultSet, RideReview> rideReviewMapper;

    @Autowired
    public RideReviewDAO(DatabaseUtils databaseUtils, Mapper<ResultSet, RideReview> rideReviewMapper) {
        this.databaseUtils = databaseUtils;
        this.rideReviewMapper = rideReviewMapper;
    }

    @Override
    public boolean save(RideReview rideReview) {
        String query = """
            INSERT INTO ride_review (reviewer_id, reviewee_id, rating, comment) 
            VALUES (?, ?, ?, ?)
            """;
        databaseUtils.execute(query,
                rideReview.getReviewer().getId(),
                rideReview.getReviewee().getId(),
                rideReview.getRating(),
                rideReview.getComment());
        return true;
    }

    @Override
    public List<RideReview> findByRevieweeId(int revieweeId) {
        String query = """
            SELECT rr.id AS review_id, rr.rating, rr.comment,
                   reviewer.id AS reviewer_id, reviewer.first_name AS reviewer_first_name, 
                   reviewer.last_name AS reviewer_last_name, reviewer.email AS reviewer_email, 
                   reviewer.phone_number AS reviewer_phone_number,
                   reviewer.date_of_birth AS reviewer_date_of_birth,
                   reviewer.password AS reviewer_password,
                   reviewer.user_type_id AS reviewer_user_type_id,
                   reviewee.id AS reviewee_id, reviewee.first_name AS reviewee_first_name, 
                   reviewee.last_name AS reviewee_last_name, reviewee.email AS reviewee_email, 
                   reviewee.phone_number AS reviewee_phone_number,
                   reviewee.date_of_birth AS reviewee_date_of_birth,
                   reviewee.password AS reviewee_password,
                   reviewee.user_type_id AS reviewee_user_type_id
            FROM ride_review rr
            JOIN "user" reviewer ON rr.reviewer_id = reviewer.id
             JOIN "user" reviewee ON rr.reviewee_id = reviewee.id
            WHERE rr.reviewee_id = ?;
            """;

        return databaseUtils.findMany(query, rideReviewMapper, revieweeId);
    }
}
