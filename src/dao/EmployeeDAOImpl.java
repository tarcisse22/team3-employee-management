package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import db.DatabaseConnection;
import model.Division;
import model.Employee;
import model.JobTitle;

/**
 * MySQL version of EmployeeDAO.
 * Each owner replaces their "not written yet" methods. Follow the pattern in
 * findById:
 * PreparedStatement with ? placeholders (never glue user input into SQL),
 * try-with-resources,
 * and mapEmployee(...) to turn a row into an Employee.
 */
public class EmployeeDAOImpl implements EmployeeDAO {

    /** Columns every employee query selects, so mapEmployee always finds them. */
    static final String EMPLOYEE_SELECT = "SELECT e.empID, e.Fname, e.Lname, e.email, e.HireDate, e.Salary, e.SSN, "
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
        if (!rs.wasNull())
            e.setJobTitle(new JobTitle(titleId, rs.getString("job_title")));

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
        if (name == null || name.isBlank())
            return new ArrayList<>();
        String like = "%" + name.trim() + "%";
        String sql = EMPLOYEE_SELECT
                + "WHERE e.Fname LIKE ? OR e.Lname LIKE ? "
                + "   OR CONCAT(e.Fname, ' ', e.Lname) LIKE ?";
        return queryList(sql, ps -> {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
        });
    }

    @Override
    public List<Employee> searchByDob(LocalDate dob) throws SQLException {
        if (dob == null)
            return new ArrayList<>();
        String sql = EMPLOYEE_SELECT
                + "JOIN demographics dem ON dem.empID = e.empID " // adjust to your schema
                + "WHERE dem.DOB = ?";
        return queryList(sql, ps -> ps.setDate(1, Date.valueOf(dob)));
    }

    @Override
    public Optional<Employee> searchBySsn(String ssn) throws SQLException {
        if (ssn == null || ssn.isBlank())
            return Optional.empty();
        String digits = ssn.replaceAll("\\D", ""); // accepts 123-45-6789 or 123456789
        String sql = EMPLOYEE_SELECT + "WHERE REPLACE(e.SSN, '-', '') = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, digits);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapEmployee(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Employee> searchByEmpId(int empID) throws SQLException {
        return findById(empID);
    }

    @Override
    public List<Employee> search(String input) throws SQLException {
        if (input == null || input.isBlank())
            return new ArrayList<>();
        String q = input.trim();

        // LinkedHashMap keeps first-found order and drops duplicates by empID
        Map<Integer, Employee> results = new LinkedHashMap<>();

        // 1. Name (always applicable to free text)
        for (Employee e : searchByName(q))
            results.putIfAbsent(e.getEmpID(), e);

        // 2. Employee ID
        try {
            int id = Integer.parseInt(q);
            searchByEmpId(id).ifPresent(e -> results.putIfAbsent(e.getEmpID(), e));
        } catch (NumberFormatException ignored) {
        }

        // 3. SSN
        if (q.matches("\\d{3}-?\\d{2}-?\\d{4}")) {
            searchBySsn(q).ifPresent(e -> results.putIfAbsent(e.getEmpID(), e));
        }

        // 4. DOB (accepts yyyy-MM-dd or MM/dd/yyyy)
        LocalDate dob = parseDate(q);
        if (dob != null) {
            for (Employee e : searchByDob(dob))
                results.putIfAbsent(e.getEmpID(), e);
        }

        return new ArrayList<>(results.values());
    }

    @FunctionalInterface
    private interface ParamSetter {
        void set(PreparedStatement ps) throws SQLException;
    }

    /** Runs a query and maps rows to employees, de-duplicating by empID. */
    private List<Employee> queryList(String sql, ParamSetter setter) throws SQLException {
        Map<Integer, Employee> unique = new LinkedHashMap<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            setter.set(ps);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Employee e = mapEmployee(rs);
                    unique.putIfAbsent(e.getEmpID(), e);
                }
            }
        }
        return new ArrayList<>(unique.values());
    }

    private static LocalDate parseDate(String s) {
        DateTimeFormatter[] formats = {
                DateTimeFormatter.ISO_LOCAL_DATE,
                DateTimeFormatter.ofPattern("M/d/yyyy")
        };
        for (DateTimeFormatter f : formats) {
            try {
                return LocalDate.parse(s, f);
            } catch (DateTimeParseException ignored) {
            }
        }
        return null;
    }

    @Override
    public boolean update(Employee employee) throws SQLException {
        String sql = "UPDATE employees SET Fname = ?, Lname = ?, email = ?, "
                + "HireDate = ?, Salary = ?, SSN = ? WHERE empID = ?";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, employee.getFirstName());
            ps.setString(2, employee.getLastName());
            ps.setString(3, employee.getEmail());
            ps.setDate(4, employee.getHireDate() == null ? null : Date.valueOf(employee.getHireDate()));
            ps.setBigDecimal(5, employee.getSalary());
            ps.setString(6, employee.getSsn());
            ps.setInt(7, employee.getEmpID());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Child tables that reference employees.empID, deleted before the employee row.
     */
    private static final String[] CHILD_TABLES = {
            "employee_job_titles",
            "employee_division",
            "demographics" // add address, payroll, etc. if your schema has them
    };

    @Override
    public boolean delete(int empID) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (String table : CHILD_TABLES) {
                    try (PreparedStatement ps = conn.prepareStatement("DELETE FROM " + table + " WHERE empID = ?")) {
                        ps.setInt(1, empID);
                        ps.executeUpdate();
                    } catch (SQLException ex) {
                        conn.rollback();
                        throw new SQLException("Failed to delete from " + table + ": " + ex.getMessage(), ex);
                    }
                }
                boolean deleted;
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM employees WHERE empID = ?")) {
                    ps.setInt(1, empID);
                    deleted = ps.executeUpdate() > 0;
                }
                conn.commit();
                return deleted;
            } catch (SQLException ex) {
                conn.rollback(); // all or nothing
                throw ex;
            }
        }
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
