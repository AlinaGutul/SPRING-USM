package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ResultSetReviewerUserMapper implements Mapper<ResultSet, User>{
    @Override
    public User map(ResultSet rs) {
        try {
            User user = new User(
                    rs.getString("reviewer_first_name"),
                    rs.getString("reviewer_last_name"),
                    rs.getDate("reviewer_date_of_birth").toLocalDate(),
                    rs.getString("reviewer_email"),
                    rs.getString("reviewer_phone_number"),
                    rs.getString("reviewer_password")
            );
            user.setId(rs.getInt("reviewer_id"));
            user.setUserType(UserType.fromId(rs.getInt("reviewer_user_type_id")));
            return user;
        } catch (SQLException e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to reviewer User");
        }
    }
}
