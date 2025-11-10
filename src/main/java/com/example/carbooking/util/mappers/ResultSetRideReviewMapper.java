package com.example.carbooking.util.mappers;

import com.example.carbooking.models.RideReview;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ResultSetRideReviewMapper implements Mapper<ResultSet, RideReview>{
    private final Mapper<ResultSet, User> reviewerUserMapper;
    private final  Mapper<ResultSet, User> revieweeUserMapper;

    @Autowired
    public ResultSetRideReviewMapper(@Qualifier("resultSetReviewerUserMapper") Mapper<ResultSet, User> reviewerUserMapper,
                                     @Qualifier("resultSetRevieweeUserMapper") Mapper<ResultSet, User> revieweeUserMapper) {
        this.reviewerUserMapper = reviewerUserMapper;
        this.revieweeUserMapper = revieweeUserMapper;
    }

    @Override
    public RideReview map(ResultSet rs) {

        try {
            RideReview rideReview = new RideReview(
                    reviewerUserMapper.map(rs),
                    revieweeUserMapper.map(rs),
                    rs.getFloat("rating"),
                    rs.getString("comment")
            );
            rideReview.setId(rs.getInt("review_id"));
            return rideReview;
        } catch (SQLException e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to RideReview");
        }
    }
}
