package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import db.DatabaseConnection;
import model.Division;
import model.Employee;
import model.JobTitle;

/**
 * MySQL version of EmployeeDAO.
 * Each owner replaces their "not written yet" methods. Follow the pattern in findById:
 * PreparedStatement with ? placeholders (never glue user input into SQL), try-with-resources,
 * and mapEmployee(...) to turn a row into an Employee.
 */
public class EmployeeDAOImpl implements EmployeeDAO {

    /** Columns every employee query selects, so mapEmployee always finds them. */
    static final String EMPLOYEE_SELECT =
        "SELECT e.empID, e.Fname, e.Lname, e.email, e.HireDate, e.Salary, e.SSN, "
      + "       jt.job_titleID, jt.job_title, d.divID, d.Name AS divName "
      + "FROM employees e "
      + "LEFT JOIN employee_job_titles ejt ON ejt.empID = e.empID "
      + "LEFT JOIN job_titles jt ON jt.job_titleID = ejt.job_titleID "
      + "LEFT JOIN employee_division ed ON ed.empid = e.empID "
      + "LEFT JOIN division d ON d.divID = ed.divID ";

    // ---- Tarcisse ----------------------------------------------------------

    @Override
    public Optional<Employee> findById(int empID) throws SQLException {
        String sql = EMPLOYEE_SELECT + "WHERE e.empID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapEmployee(rs)) : Optional.empty();
            }
        }
    }

    /** Turns the current row of an EMPLOYEE_SELECT query into an Employee. */
    static Employee mapEmployee(ResultSet rs) throws SQLException {
        Date hire = rs.getDate("HireDate");
        Employee e = new Employee(
            rs.getInt("empID"),
            rs.getString("Fname"),
            rs.getString("Lname"),
            rs.getString("email"),
            hire == null ? null : hire.toLocalDate(),
            rs.getBigDecimal("Salary"),
            rs.getString("SSN"));

        int titleId = rs.getInt("job_titleID");
        if (!rs.wasNull()) e.setJobTitle(new JobTitle(titleId, rs.getString("job_title")));

        int divId = rs.getInt("divID");
        if (!rs.wasNull()) {
            Division d = new Division();
            d.setDivID(divId);
            d.setName(rs.getString("divName"));
            e.setDivision(d);
        }
        return e;
    }

    // ---- Search / update / delete owner -------------------------------------

    @Override
    public List<Employee> searchByName(String name) throws SQLException {
        throw new UnsupportedOperationException("searchByName not written yet");
    }

    @Override
    public List<Employee> searchByDob(LocalDate dob) throws SQLException {
        throw new UnsupportedOperationException("searchByDob not written yet");
    }

    @Override
    public Optional<Employee> searchBySsn(String ssn) throws SQLException {
        throw new UnsupportedOperationException("searchBySsn not written yet");
    }

    @Override
    public boolean update(Employee employee) throws SQLException {
        throw new UnsupportedOperationException("update not written yet");
    }

    @Override
    public boolean delete(int empID) throws SQLException {
        throw new UnsupportedOperationException("delete not written yet");
    }

    // ---- Chloe ---------------------------------------------------------------

    @Override
    public int add(Employee employee) throws SQLException {
        throw new UnsupportedOperationException("add not written yet");
    }

    @Override
    public int nextEmpId() throws SQLException {
        throw new UnsupportedOperationException("nextEmpId not written yet");
    }

    @Override
    public int applyRaise(BigDecimal percent, BigDecimal minSalary, BigDecimal maxSalary) throws SQLException {
        throw new UnsupportedOperationException("applyRaise not written yet");
    }
}
