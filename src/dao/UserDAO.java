package dao;

import java.sql.SQLException;
import java.util.Optional;

import model.Role;
import model.User;

/** Login accounts (users table). Owner: Tarcisse. */
public interface UserDAO {

    /** The user if the username exists and the password matches, otherwise empty. */
    Optional<User> login(String username, char[] password) throws SQLException;

    /** Creates a login with a hashed password. empID can be null. Returns the new userID. */
    int createUser(String username, char[] password, Role role, Integer empID) throws SQLException;
}
