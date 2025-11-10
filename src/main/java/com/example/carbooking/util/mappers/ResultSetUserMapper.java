package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;

@Component
public class ResultSetUserMapper implements Mapper<ResultSet, User>{
    @Override
    public User map(ResultSet rs) {
        try {
            User user = new User(
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getDate("date_of_birth").toLocalDate(),
                    rs.getString("email"),
                    rs.getString("phone_number"),
                    rs.getString("password")
            );
            user.setId(rs.getInt("id"));
            user.setUserType(UserType.fromId(rs.getInt("user_type_id")));
            return user;
        } catch (Exception e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to User");
        }
    }
}
