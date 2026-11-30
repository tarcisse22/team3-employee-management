
package ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.DateTimeException;
import java.util.List;
import java.util.Map;

import dao.ReportDAO;
import dao.ReportDAOImpl;
import model.Employee;
import model.PayStatement;
import model.User;

public class ReportMenu {

    private final User user;
    private final ReportDAO reportDAO;

    public ReportMenu(User user) {
        this.user = user;
        this.reportDAO = new ReportDAOImpl();
    }

    // Displays the reports available to HR admins
    public void show() {

        if (!user.canViewAllEmployees()) {
            System.out.println("Access denied.");
            return;
        }

        while (true) {

            System.out.println("\n=== HR Reports ===");
            System.out.println("1. Monthly total pay by job title");
            System.out.println("2. Monthly total pay by division");
            System.out.println("3. New hires within a date range");
            System.out.println("4. Employees grouped by job title");
            System.out.println("0. Return to main menu");

            int choice = ConsoleInput.readInt("Choose: ");

            switch (choice) {
                case 1 -> showPayByJobTitle();
                case 2 -> showPayByDivision();
                case 3 -> showNewHires();
                case 4 -> showEmployeesByJobTitle();
                case 0, -1 -> {
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // Report 1: Displays the logged-in employee's pay history
    public void showPayHistory() {

        if (user.getEmpID() == null) {
            System.out.println("No employee record linked to this account.");
            return;
        }

        try {
            List<PayStatement> history =
                reportDAO.payHistory(user.getEmpID());

            System.out.println("\n=== My Pay History ===");

            if (history.isEmpty()) {
                System.out.println("No pay statements found.");
                return;
            }

            for (PayStatement pay : history) {

                System.out.println("--------------------------------");
                System.out.println("Pay ID: " + pay.getPayID());
                System.out.println("Pay date: " + pay.getPayDate());
                System.out.println("Gross pay: $" + pay.getEarnings());
                System.out.println("Federal tax: $" + pay.getFedTax());
                System.out.println("Medicare: $" + pay.getFedMed());
                System.out.println("Social Security: $" + pay.getFedSS());
                System.out.println("State tax: $" + pay.getStateTax());
                System.out.println("401k: $" + pay.getRetire401k());
                System.out.println("Health care: $" + pay.getHealthCare());
                System.out.println("Net pay: $" + pay.getNetPay());
            }

        } catch (SQLException e) {
            System.out.println("Unable to load pay history: "
                + e.getMessage());
        }
    }

    // Report 2: Monthly total pay by job title
    public void showPayByJobTitle() {

        if (!user.canViewAllEmployees()) {
            System.out.println("Access denied.");
            return;
        }

        try {
            YearMonth month = YearMonth.parse(
                ConsoleInput.readLine("Enter month (YYYY-MM): ")
            );

            Map<String, BigDecimal> totals =
                reportDAO.totalPayByJobTitle(month);

            System.out.println("\n=== Monthly Pay by Job Title ===");
            System.out.println("Month: " + month);

            printTotals(totals);

        } catch (DateTimeException e) {
            System.out.println("Invalid month. Use YYYY-MM.");
        } catch (SQLException e) {
            System.out.println("Unable to load report: "
                + e.getMessage());
        }
    }

    // Report 3: Monthly total pay by division
    public void showPayByDivision() {

        if (!user.canViewAllEmployees()) {
            System.out.println("Access denied.");
            return;
        }

        try {
            YearMonth month = YearMonth.parse(
                ConsoleInput.readLine("Enter month (YYYY-MM): ")
            );

            Map<String, BigDecimal> totals =
                reportDAO.totalPayByDivision(month);

            System.out.println("\n=== Monthly Pay by Division ===");
            System.out.println("Month: " + month);

            printTotals(totals);

        } catch (DateTimeException e) {
            System.out.println("Invalid month. Use YYYY-MM.");
        } catch (SQLException e) {
            System.out.println("Unable to load report: "
                + e.getMessage());
        }
    }

    // Report 4: Employees hired within a selected date range
    public void showNewHires() {

        try {
            LocalDate from = LocalDate.parse(
                ConsoleInput.readLine("Start date (YYYY-MM-DD): ")
            );

            LocalDate to = LocalDate.parse(
                ConsoleInput.readLine("End date (YYYY-MM-DD): ")
            );

            if (from.isAfter(to)) {
                System.out.println("Start date cannot be after end date.");
                return;
            }

            List<Employee> employees =
                reportDAO.newHires(from, to);

            System.out.println("\n=== New Hires Report ===");
            System.out.println("From: " + from + " To: " + to);

            if (employees.isEmpty()) {
                System.out.println("No employees found.");
                return;
            }

            System.out.printf("%-8s %-25s %-15s%n",
                "ID", "Employee", "Hire Date");

            for (Employee employee : employees) {
                System.out.printf("%-8d %-25s %-15s%n",
                    employee.getEmpID(),
                    employee.getFullName(),
                    employee.getHireDate());
            }

            System.out.println("Total new hires: " + employees.size());

        } catch (DateTimeException e) {
            System.out.println("Invalid date. Use YYYY-MM-DD.");
        } catch (SQLException e) {
            System.out.println("Unable to load report: "
                + e.getMessage());
        }
    }

    // Report 5: Displays employees grouped by job title
    public void showEmployeesByJobTitle() {

        if (!user.canViewAllEmployees()) {
            System.out.println("Access denied.");
            return;
        }

        try {
            Map<String, List<Employee>> groups =
                reportDAO.employeesByJobTitle();

            System.out.println("\n=== Employees by Job Title ===");

            if (groups.isEmpty()) {
                System.out.println("No employees found.");
                return;
            }

            for (Map.Entry<String, List<Employee>> entry
                    : groups.entrySet()) {

                System.out.println("\nJob Title: " + entry.getKey());
                System.out.println("--------------------------------");

                for (Employee employee : entry.getValue()) {
                    System.out.println(employee.getEmpID()
                        + " - " + employee.getFullName());
                }

                System.out.println("Total employees: "
                    + entry.getValue().size());
            }

        } catch (SQLException e) {
            System.out.println("Unable to load report: "
                + e.getMessage());
        }
    }

    // Displays the monthly earnings for each group
    private void printTotals(Map<String, BigDecimal> totals) {

        if (totals.isEmpty()) {
            System.out.println("No payroll records found for this month.");
            return;
        }

        System.out.printf("%-30s %15s%n", "Category", "Total Pay");
        System.out.println("----------------------------------------------");

        for (Map.Entry<String, BigDecimal> entry
                : totals.entrySet()) {

            BigDecimal amount = entry.getValue();

            if (amount == null) {
                amount = BigDecimal.ZERO;
            }

            System.out.printf("%-30s $%,14.2f%n",
                entry.getKey(), amount);
        }
    }
}
