package ui;

import java.sql.SQLException;

import dao.UserDAO;
import dao.UserDAOImpl;
import model.Role;

/**
 * Run this once to create login accounts (passwords are hashed, so you can't type them into SQL).
 *   java -cp "bin;lib\*" ui.CreateUserTool
 */
public class CreateUserTool {

    public static void main(String[] args) {
        UserDAO users = new UserDAOImpl();
        System.out.println("=== Create a login ===");
        String username = ConsoleInput.readLine("Username: ");
        char[] password = ConsoleInput.readPassword("Password: ");
        String roleText = ConsoleInput.readLine("Role (HR_ADMIN or EMPLOYEE): ").toUpperCase();
        String empText = ConsoleInput.readLine("empID it belongs to (blank for none): ");

        try {
            Role role = Role.valueOf(roleText);
            Integer empID = empText.isEmpty() ? null : Integer.valueOf(empText);
            int id = users.createUser(username, password, role, empID);
            System.out.println("Created user #" + id + ": " + username + " (" + role + ")");
        } catch (IllegalArgumentException e) {
            System.out.println("Role must be HR_ADMIN or EMPLOYEE, and empID must be a number.");
        } catch (SQLException e) {
            System.out.println("Could not create the user: " + e.getMessage());
        }
    }
}
