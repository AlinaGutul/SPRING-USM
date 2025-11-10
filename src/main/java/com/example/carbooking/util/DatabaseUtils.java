package com.example.carbooking.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class DatabaseUtils {
    private final DataSource dataSource;

    @Autowired
    public DatabaseUtils(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void execute(String query, Object... args) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            setParameters(statement, args);
            statement.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        }
    }

    public void execute(String query, Consumer<PreparedStatement> statementConsumer) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statementConsumer.accept(statement);
            statement.execute();
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        }
    }

    public <T> T findOne(String query, Function<ResultSet, T> mapper, Object... args) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            setParameters(statement, args);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    T result = mapper.apply(resultSet);
                    if (resultSet.next()) {
                        throw new RuntimeException("Query returned more than one result");
                    }
                    return result;
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        }
    }

    public <T> List<T> findMany(String query, Function<ResultSet, T> mapper, Object... args) {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            setParameters(statement, args);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(mapper.apply(resultSet));
                }
                return results;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error executing query", e);
        }
    }

    private void setParameters(PreparedStatement statement, Object... args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            statement.setObject(i + 1, args[i]);
        }
    }
}
