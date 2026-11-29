package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Optional;

import db.DatabaseConnection;
import model.Role;
import model.User;
import security.PasswordHasher;

/** MySQL version of UserDAO. */
public class UserDAOImpl implements UserDAO {

    @Override
    public Optional<User> login(String username, char[] password) throws SQLException {
        String sql = "SELECT userID, username, password_hash, role, empID FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !PasswordHasher.verify(password, rs.getString("password_hash"))) {
                    return Optional.empty();   // same answer for "no such user" and "wrong password"
                }
                int empID = rs.getInt("empID");
                Integer emp = rs.wasNull() ? null : empID;
                Role role = Role.valueOf(rs.getString("role"));
                return Optional.of(User.of(role, rs.getInt("userID"), rs.getString("username"), emp));
            }
        }
    }

    @Override
    public int createUser(String username, char[] password, Role role, Integer empID) throws SQLException {
        String sql = "INSERT INTO users (username, password_hash, role, empID) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, username);
            ps.setString(2, PasswordHasher.hash(password));
            ps.setString(3, role.name());
            if (empID == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, empID);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }
}
