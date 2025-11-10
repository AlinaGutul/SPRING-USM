package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ResultSetRevieweeUserMapper implements Mapper<ResultSet, User>{
    @Override
    public User map(ResultSet rs) {
        try {
            User user = new User(
                    rs.getString("reviewee_first_name"),
                    rs.getString("reviewee_last_name"),
                    rs.getDate("reviewee_date_of_birth").toLocalDate(),
                    rs.getString("reviewee_email"),
                    rs.getString("reviewee_phone_number"),
                    rs.getString("reviewee_password")
            );
            user.setId(rs.getInt("reviewee_id"));
            user.setUserType(UserType.fromId(rs.getInt("reviewee_user_type_id")));
            return user;
        } catch (SQLException e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to reviewee User");
        }
    }
}
