package ui;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

import dao.EmployeeDAO;
import dao.EmployeeDAOImpl;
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
            case 1 -> searchEmployees();
            case 2 -> new AddEmployeeScreen((EmployeeDAOImpl) employeeDAO).show();
            case 3 -> new SalaryRaiseScreen((EmployeeDAOImpl) employeeDAO).show();
            case 4 -> new ReportMenu(user).show();
            default -> System.out.println("Not an option.");
        }
    }

    private void handleEmployee(int choice) {
        switch (choice) {
            case 1 -> showMyInfo();
            case 2 -> new ReportMenu(user).showPayHistory();
            case 3 -> new ReportMenu(user).showNewHires();
            default -> System.out.println("Not an option.");
        }
    }

    private void searchEmployees() {
        StringBuilder term = new StringBuilder();
        List<Employee> searchResults = liveSearch(term);
        if (searchResults == null)
            return; // cancelled with Ctrl+C
        /**
         * Loop the user with actions they can perform on the search results,
         * until they go back to the main menu.
         * ACTIONS: update, delete, back to search, back to main menu
         */
        manageSearchResults(term.toString(), searchResults);
    }

    /** Raw-mode live search. Returns the final results, or null if cancelled. */
    private List<Employee> liveSearch(StringBuilder searchTerm) {
        try (Terminal terminal = TerminalBuilder.builder().system(true).build()) {
            terminal.enterRawMode();
            SearchScreen searchScreen = new SearchScreen();
            List<Employee> results = List.of();

            searchScreen.show();

            while (true) {
                int ch = terminal.reader().read();

                if (ch == -1 || ch == 3)
                    return null; // EOF or Ctrl+C
                if (ch == '\r' || ch == '\n')
                    return results; // Enter: stop taking input

                if (ch == 127 || ch == 8) { // Backspace
                    if (searchTerm.length() > 0)
                        searchTerm.setLength(searchTerm.length() - 1);
                } else if (ch >= 32) { // printable characters only
                    searchTerm.append((char) ch);
                } else {
                    continue;
                }

                results = runSearch(searchTerm.toString());
                searchScreen.show(searchTerm.toString(), results);
            }
        } catch (IOException e) {
            System.err.println("Terminal error: " + e.getMessage());
            return null;
        }
    }

    private List<Employee> runSearch(String term) {
        if (term.isBlank())
            return List.of();
        try {
            return employeeDAO.search(term);
        } catch (SQLException ex) {
            System.err.println("Search failed: " + ex.getMessage());
            return List.of();
        }
    }

    /**
     * Results screen: pick an employee ID, then update or delete. Loops until the
     * user goes back.
     */
    private void manageSearchResults(String term, List<Employee> results) {
        SearchScreen searchScreen = new SearchScreen();
        List<Employee> current = new ArrayList<>(results);

        while (true) {
            searchScreen.showResults(term, current);
            if (current.isEmpty()) {
                ConsoleInput.readLine("\nPress Enter to go back...");
                return;
            }

            int id = ConsoleInput.readInt("\nEnter an employee ID to update/delete (0 to go back): ");
            if (id == 0 || id == -1)
                return;

            Employee selected = null;
            for (Employee e : current) {
                if (e.getEmpID() == id) {
                    selected = e;
                    break;
                }
            }
            if (selected == null) {
                System.out.println("ID " + id + " is not in the results above.");
                ConsoleInput.readLine("Press Enter to continue...");
                continue;
            }
            manageEmployee(selected, current);
        }
    }

    /**
     * Shows one employee and offers update / delete. Keeps `current` in sync with
     * the outcome.
     */
    private void manageEmployee(Employee selected, List<Employee> current) {
        ConsoleTools.clearScreen();
        System.out.println("\n=== Selected employee ===\n");
        printEmployee(selected);
        System.out.println("\n1. Update this employee");
        System.out.println("2. Delete this employee");
        System.out.println("0. Back to results");

        int choice = ConsoleInput.readInt("Choose: ");
        try {
            if (choice == 1) {
                if (new UpdateEmployeeScreen(employeeDAO).show(selected)) {
                    // reload so the results show what is really in the database
                    Optional<Employee> fresh = employeeDAO.findById(selected.getEmpID());
                    int idx = current.indexOf(selected);
                    if (idx >= 0 && fresh.isPresent())
                        current.set(idx, fresh.get());
                }
            } else if (choice == 2) {
                if (new DeleteEmployeeScreen(employeeDAO).show(selected)) {
                    current.remove(selected);
                }
            }
        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
            ConsoleInput.readLine("Press Enter to continue...");
        }
    }

    /**
     * A general employee can only ever see the record linked to their own login.
     */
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
