package ui;

import java.sql.SQLException;

import dao.EmployeeDAO;
import model.Employee;

public class DeleteEmployeeScreen {

    private final EmployeeDAO dao;

    public DeleteEmployeeScreen(EmployeeDAO dao) {
        this.dao = dao;
    }

    /** Returns true if the employee was deleted. */
    public boolean show(Employee e) throws SQLException {
        ConsoleTools.clearScreen();
        System.out.println("\n=== Delete employee ===\n");
        System.out.println("Employee ID : " + e.getEmpID());
        System.out.println("Name        : " + e.getFullName());
        System.out.println("Email       : " + e.getEmail());
        System.out.println("\nThis permanently removes the employee and all of their related records.");

        String typed = ConsoleInput.readLine(
            "Type the employee ID (" + e.getEmpID() + ") to confirm, or press Enter to cancel: ");
        if (typed == null || !typed.trim().equals(String.valueOf(e.getEmpID()))) {
            System.out.println("Delete cancelled.");
            ConsoleInput.readLine("Press Enter to continue...");
            return false;
        }

        boolean deleted = dao.delete(e.getEmpID());
        System.out.println(deleted ? "Employee deleted." : "Employee was not found.");
        ConsoleInput.readLine("Press Enter to continue...");
        return deleted;
    }
}