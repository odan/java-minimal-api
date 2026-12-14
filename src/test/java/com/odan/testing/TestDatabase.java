package com.odan.testing;

import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import javax.sql.DataSource;

public final class TestDatabase
{

    private static DataSource dataSource;

    private TestDatabase()
    {
    }

    static void bind(DataSource source)
    {
        dataSource = source;
    }

    public static void clearUsers()
    {
        execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE");
    }

    public static String password(String username)
    {
        try (var connection = dataSource.getConnection();
                var statement = connection.prepareStatement("SELECT password FROM users WHERE username = ?")) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                return result.getString(1);
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static StoredUser user(String username)
    {
        try (var connection = dataSource.getConnection();
                var statement = connection.prepareStatement(
                        "SELECT email, password, first_name, last_name, date_of_birth, role FROM users WHERE username = ?")) {
            statement.setString(1, username);
            try (var result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }

                var birth = result.getDate("date_of_birth");

                return new StoredUser(
                        result.getString("email"),
                        result.getString("password"),
                        result.getString("first_name"),
                        result.getString("last_name"),
                        birth == null ? null : birth.toLocalDate(),
                        result.getString("role"));
            }
        } catch (SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void insertUser(String username, String email)
    {
        try (var connection = dataSource.getConnection();
                var statement = connection.prepareStatement("INSERT INTO users (username, email) VALUES (?, ?)")) {
            statement.setString(1, username);

            if (email == null) {
                statement.setNull(2, Types.VARCHAR);
            } else {
                statement.setString(2, email);
            }
            statement.executeUpdate();
        } catch (SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public record StoredUser(
            String email,
            String password,
            String firstName,
            String lastName,
            LocalDate dateOfBirth,
            String role) {
    }

    private static void execute(String sql)
    {
        try (var connection = dataSource.getConnection(); var statement = connection.createStatement()) {
            statement.execute(sql);
        } catch (SQLException exception) {
            throw new IllegalStateException(exception);
        }
    }
}
