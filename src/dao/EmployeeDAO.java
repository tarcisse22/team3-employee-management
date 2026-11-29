package dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import model.Employee;

/**
 * Everything the app can do with employee records.
 * The UI only talks to this interface, never to SQL directly.
 *
 * Owners (see the team plan):
 * findById -> Tarcisse (used by login + employee view)
 * searchByName/Dob/Ssn, update, delete -> search/update/delete owner
 * add, nextEmpId, applyRaise -> Chloe
 */
public interface EmployeeDAO {

    // ---- Search ------------------------------------------------------------

    /** The employee with this empID, or empty if there is none. */
    Optional<Employee> findById(int empID) throws SQLException;

    /** Employees whose first or last name contains the text (case-insensitive). */
    List<Employee> searchByName(String name) throws SQLException;

    /** Employees born on this date. */
    List<Employee> searchByDob(LocalDate dob) throws SQLException;

    /** The employee with this exact SSN, or empty. */
    Optional<Employee> searchBySsn(String ssn) throws SQLException;

    Optional<Employee> searchByEmpId(int empID) throws SQLException;

    List<Employee> search(String input) throws SQLException;

    // ---- Change data (HR admin only) --------------------------------------

    /**
     * Saves every field of the employee (and their address/demographics if set).
     * Returns true if a row changed.
     */
    boolean update(Employee employee) throws SQLException;

    /**
     * Deletes the employee and their rows in related tables. Returns true if they
     * existed. The UI asks to confirm first.
     */
    boolean delete(int empID) throws SQLException;

    /**
     * Inserts a new employee and returns the empID it was given. Ignores any empID
     * already set on the object.
     */
    int add(Employee employee) throws SQLException;

    /** The next unused empID (employees.empID is not AUTO_INCREMENT). */
    int nextEmpId() throws SQLException;

    /**
     * Raises the salary of everyone whose salary is between min and max (inclusive)
     * by percent.
     * Example: applyRaise(new BigDecimal("3.2"), new BigDecimal("58000"), new
     * BigDecimal("105000")).
     * Returns how many employees were updated.
     */
    int applyRaise(BigDecimal percent, BigDecimal minSalary, BigDecimal maxSalary) throws SQLException;
}
