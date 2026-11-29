package ui;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.Optional;

import dao.UserDAO;
import model.User;

/** Asks for username and password. Three tries, then the program stops. */
public class LoginScreen {

    private static final int MAX_ATTEMPTS = 3;
    private final UserDAO userDAO;

    public LoginScreen(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public Optional<User> show() {
        System.out.println("=== Company Z Employee Management - Login ===");
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            String username = ConsoleInput.readLine("Username: ");
            char[] password = ConsoleInput.readPassword("Password: ");
            try {
                Optional<User> user = userDAO.login(username, password);
                if (user.isPresent()) {
                    System.out.println("Welcome, " + user.get().getUsername() + ".");
                    return user;
                }
                System.out.println("Wrong username or password. "
                        + (MAX_ATTEMPTS - attempt) + " tries left.");
            } catch (SQLException e) {
                System.out.println("Could not reach the database: " + e.getMessage());
                return Optional.empty();
            } finally {
                Arrays.fill(password, ' ');   // don't keep the password in memory
            }
        }
        System.out.println("Too many failed attempts.");
        return Optional.empty();
    }
}
