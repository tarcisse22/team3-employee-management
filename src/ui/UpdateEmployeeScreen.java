package ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import dao.EmployeeDAO;
import model.Employee;

public class UpdateEmployeeScreen {

    private final EmployeeDAO dao;

    public UpdateEmployeeScreen(EmployeeDAO dao) {
        this.dao = dao;
    }

    /** Returns true if the employee was changed in the database. */
    public boolean show(Employee e) throws SQLException {
        ConsoleTools.clearScreen();
        System.out.println("\n=== Update employee #" + e.getEmpID() + " (" + e.getFullName() + ") ===");
        System.out.println("Press Enter on a field to keep its current value.\n");

        String first = askText("First name", e.getFirstName());
        String last  = askText("Last name", e.getLastName());
        String email = askEmail(e.getEmail());
        LocalDate hire = askDate(e.getHireDate());
        BigDecimal salary = askSalary(e.getSalary());
        String ssn = askSsn(e.getSsn(), e.getMaskedSsn());

        String answer = ConsoleInput.readLine("\nSave these changes? (y/n): ");
        if (answer == null || !answer.trim().equalsIgnoreCase("y")) {
            System.out.println("Update cancelled.");
            ConsoleInput.readLine("Press Enter to continue...");
            return false;
        }

        e.setFirstName(first);
        e.setLastName(last);
        e.setEmail(email);
        e.setHireDate(hire);
        e.setSalary(salary);
        e.setSsn(ssn);

        boolean changed = dao.update(e);
        System.out.println(changed ? "Employee updated." : "No changes were saved.");
        ConsoleInput.readLine("Press Enter to continue...");
        return changed;
    }

    // ---- prompts (each re-asks until the value is valid) ----

    private String askText(String label, String current) {
        while (true) {
            String in = ConsoleInput.readLine(label + " [" + nz(current) + "]: ");
            if (in == null || in.isBlank()) return current;
            return in.trim();
        }
    }

    private String askEmail(String current) {
        while (true) {
            String in = ConsoleInput.readLine("Email [" + nz(current) + "]: ");
            if (in == null || in.isBlank()) return current;
            if (in.contains("@") && !in.contains(" ")) return in.trim();
            System.out.println("  Please enter a valid email address.");
        }
    }

    private LocalDate askDate(LocalDate current) {
        while (true) {
            String in = ConsoleInput.readLine("Hire date (yyyy-MM-dd) [" + nz(current) + "]: ");
            if (in == null || in.isBlank()) return current;
            try {
                return LocalDate.parse(in.trim());
            } catch (DateTimeParseException ex) {
                System.out.println("  Use the format yyyy-MM-dd, e.g. 2021-03-15.");
            }
        }
    }

    private BigDecimal askSalary(BigDecimal current) {
        while (true) {
            String in = ConsoleInput.readLine("Salary [" + nz(current) + "]: ");
            if (in == null || in.isBlank()) return current;
            try {
                BigDecimal v = new BigDecimal(in.trim().replace(",", ""));
                if (v.signum() >= 0) return v;
            } catch (NumberFormatException ignored) { }
            System.out.println("  Enter a non-negative number, e.g. 72500.00.");
        }
    }

    private String askSsn(String current, String masked) {
        while (true) {
            String in = ConsoleInput.readLine("SSN [" + nz(masked) + "]: ");
            if (in == null || in.isBlank()) return current;
            if (in.trim().matches("\\d{3}-?\\d{2}-?\\d{4}")) return in.trim();
            System.out.println("  Use the format 123-45-6789.");
        }
    }

    private static String nz(Object o) {
        return o == null ? "-" : o.toString();
    }
}