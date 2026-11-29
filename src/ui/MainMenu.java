package ui;

import java.sql.SQLException;

import dao.EmployeeDAO;
import model.Employee;
import model.User;

/**
 * Shows only the options the logged-in user is allowed to use.
 * Teammates: replace the "coming soon" lines with calls to your screens.
 */
public class MainMenu {

    private final User user;
    private final EmployeeDAO employeeDAO;

    public MainMenu(User user, EmployeeDAO employeeDAO) {
        this.user = user;
        this.employeeDAO = employeeDAO;
    }

    public void show() {
        while (true) {
            System.out.println();
            System.out.println("=== Main menu (" + user.getRole() + ") ===");
            if (user.canEditEmployees()) {
                System.out.println("1. Search employees (edit / delete)");
                System.out.println("2. Add new employee");
                System.out.println("3. Salary raise for a salary range");
                System.out.println("4. Reports");
            } else {
                System.out.println("1. View my information");
                System.out.println("2. My pay history");
                System.out.println("3. New hires in a date range");
            }
            System.out.println("0. Log out");

            int choice = ConsoleInput.readInt("Choose: ");
            if (choice == 0 || choice == -1) {
                System.out.println("Logged out.");
                return;
            }
            if (user.canEditEmployees()) {
                handleAdmin(choice);
            } else {
                handleEmployee(choice);
            }
        }
    }

    private void handleAdmin(int choice) {
        switch (choice) {
            case 1 -> System.out.println("Search / update / delete: coming soon");
            case 2 -> System.out.println("Add employee: coming soon");
            case 3 -> System.out.println("Salary raise: coming soon");
            case 4 -> System.out.println("Reports: coming soon");
            default -> System.out.println("Not an option.");
        }
    }

    private void handleEmployee(int choice) {
        switch (choice) {
            case 1 -> showMyInfo();
            case 2 -> System.out.println("Pay history: coming soon");
            case 3 -> System.out.println("New hires report: coming soon");
            default -> System.out.println("Not an option.");
        }
    }

    /** A general employee can only ever see the record linked to their own login. */
    private void showMyInfo() {
        if (user.getEmpID() == null) {
            System.out.println("This login is not linked to an employee record.");
            return;
        }
        try {
            employeeDAO.findById(user.getEmpID()).ifPresentOrElse(this::printEmployee,
                    () -> System.out.println("Employee record not found."));
        } catch (SQLException e) {
            System.out.println("Could not load your information: " + e.getMessage());
        }
    }

    private void printEmployee(Employee e) {
        System.out.println("Employee ID : " + e.getEmpID());
        System.out.println("Name        : " + e.getFullName());
        System.out.println("Email       : " + e.getEmail());
        System.out.println("Hire date   : " + e.getHireDate());
        System.out.println("Job title   : " + e.getJobTitle());
        System.out.println("Division    : " + e.getDivision());
        System.out.println("Salary      : " + e.getSalary());
        System.out.println("SSN         : " + e.getMaskedSsn());
    }
}
