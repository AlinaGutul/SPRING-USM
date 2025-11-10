package com.example.carbooking.util.mappers;

import com.example.carbooking.enums.UserType;
import com.example.carbooking.models.User;
import com.example.carbooking.util.exceptions.ActionNotAllowedException;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class ResultSetOwnerUserMapper implements Mapper<ResultSet, User> {
    @Override
    public User map(ResultSet rs) {
        try {
            User user = new User(
                    rs.getString("owner_first_name"),
                    rs.getString("owner_last_name"),
                    rs.getDate("owner_date_of_birth").toLocalDate(),
                    rs.getString("owner_email"),
                    rs.getString("owner_phone_number"),
                    rs.getString("owner_password")
            );
            user.setId(rs.getInt("owner_id"));
            user.setUserType(UserType.fromId(rs.getInt("owner_user_type_id")));
            return user;

        } catch (SQLException e) {
            throw new ActionNotAllowedException("Error mapping ResultSet to User");
        }
    }
}
