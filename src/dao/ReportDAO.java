package dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import model.Employee;
import model.PayStatement;

/**
 * The payroll and HR reports from the user story. Owner: reports owner.
 */
public interface ReportDAO {

    /** One employee's pay statements, most recent pay date first. (General employee: their own only.) */
    List<PayStatement> payHistory(int empID) throws SQLException;

    /** Total earnings paid in the month, per job title. Key = job title, value = total. (HR admin) */
    Map<String, BigDecimal> totalPayByJobTitle(YearMonth month) throws SQLException;

    /** Total earnings paid in the month, per division. Key = division name, value = total. (HR admin) */
    Map<String, BigDecimal> totalPayByDivision(YearMonth month) throws SQLException;

    /** Employees hired between from and to (inclusive), oldest hire first. (All employees) */
    List<Employee> newHires(LocalDate from, LocalDate to) throws SQLException;

    /** Every employee grouped by job title. Key = job title. (HR admin) */
    Map<String, List<Employee>> employeesByJobTitle() throws SQLException;
}
