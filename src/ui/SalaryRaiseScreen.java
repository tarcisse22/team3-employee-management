package ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.util.List;

import dao.EmployeeDAOImpl;
import dao.EmployeeDAOImpl.RaiseLine;

/** HR admin screen: percent raise for every employee inside a salary range. */
public class SalaryRaiseScreen {

    private final EmployeeDAOImpl dao;

    public SalaryRaiseScreen(EmployeeDAOImpl dao) {
        this.dao = dao;
    }

    public void show() {
        ConsoleTools.clearScreen();
        System.out.println("\n=== Salary raise for a salary range ===");
        System.out.println("Inputs: percent, minimum salary, maximum salary.");
        System.out.println("Only employees inside that range are changed.\n");

        try {
            BigDecimal percent = askPercent();
            BigDecimal minSalary = askMoney("Minimum salary: ");
            BigDecimal maxSalary = askMoney("Maximum salary: ");

            List<RaiseLine> preview = dao.previewRaise(percent, minSalary, maxSalary);
            if (preview.isEmpty()) {
                System.out.println("No employees have a salary in that range. Nothing was updated.");
                ConsoleInput.readLine("Press Enter to continue...");
                return;
            }

            System.out.println();
            for (RaiseLine line : preview) {
                System.out.println(line.getEmpID() + "  " + line.getName()
                        + "  " + line.getCurrentSalary() + " -> " + line.getNewSalary());
            }
            String answer = ConsoleInput.readLine("Apply this raise? Type yes to save: ");
            if (!"yes".equalsIgnoreCase(answer)) {
                System.out.println("Raise cancelled. Salaries are unchanged.");
                ConsoleInput.readLine("Press Enter to continue...");
                return;
            }

            int updated = dao.applyRaise(percent, minSalary, maxSalary);
            System.out.println("Updated " + updated + " employee" + (updated == 1 ? "" : "s") + ".");
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
            System.out.println("No salary was changed.");
        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
            System.out.println("No salary was changed.");
        }
        ConsoleInput.readLine("Press Enter to continue...");
    }

    private BigDecimal askPercent() {
        while (true) {
            String value = ConsoleInput.readLine("Percent: ");
            try {
                BigDecimal percent = new BigDecimal(value.trim());
                if (percent.compareTo(BigDecimal.ZERO) > 0 && percent.compareTo(new BigDecimal("100")) <= 0) {
                    return percent;
                }
                System.out.println("  Percent must be greater than 0 and no more than 100.");
            } catch (NumberFormatException ex) {
                System.out.println("  Enter a number, for example 5.");
            }
        }
    }

    private BigDecimal askMoney(String prompt) {
        while (true) {
            String value = ConsoleInput.readLine(prompt);
            try {
                BigDecimal money = new BigDecimal(value.trim().replace(",", "")).setScale(2, RoundingMode.HALF_UP);
                if (money.signum() >= 0) {
                    return money;
                }
            } catch (NumberFormatException | ArithmeticException ignored) {
            }
            System.out.println("  Enter a salary, for example 40000.");
        }
    }
}
