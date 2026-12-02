package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
import model.Address;
import model.City;
import model.Demographics;
import model.Division;
import model.Employee;
import model.JobTitle;
import model.State;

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

    /** One employee who would be included in a salary-range raise. */
    public static final class RaiseLine {
        private final int empID;
        private final String name;
        private final BigDecimal currentSalary;
        private final BigDecimal newSalary;

        public RaiseLine(int empID, String name, BigDecimal currentSalary, BigDecimal newSalary) {
            this.empID = empID;
            this.name = name;
            this.currentSalary = currentSalary;
            this.newSalary = newSalary;
        }

        public int getEmpID() { return empID; }
        public String getName() { return name; }
        public BigDecimal getCurrentSalary() { return currentSalary; }
        public BigDecimal getNewSalary() { return newSalary; }
    }

    @Override
    public int add(Employee employee) throws SQLException {
        validateNewEmployee(employee);
        int empId = nextEmpId();
        employee.setEmpID(empId);
        if (employee.getDemographics() != null) {
            employee.getDemographics().setEmpID(empId);
        }
        if (employee.getAddress() != null) {
            employee.getAddress().setEmpID(empId);
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                insertEmployee(conn, employee);
                insertDemographics(conn, employee);
                insertAddress(conn, employee);
                insertDivision(conn, empId, employee.getDivision().getDivID());
                insertJobTitle(conn, empId, employee.getJobTitle().getJobTitleID());
                conn.commit();
                return empId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    @Override
    public int nextEmpId() throws SQLException {
        String sql = "SELECT COALESCE(MAX(empID), 0) + 1 FROM employees";
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    /**
     * Employees inside the range, with the salary this raise would give them.
     * Does not write to the database.
     */
    public List<RaiseLine> previewRaise(BigDecimal percent, BigDecimal minSalary, BigDecimal maxSalary)
            throws SQLException {
        checkRaise(percent, minSalary, maxSalary);
        String sql = "SELECT empID, Fname, Lname, Salary FROM employees "
                + "WHERE Salary >= ? AND Salary <= ? ORDER BY empID";
        List<RaiseLine> lines = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, minSalary);
            ps.setBigDecimal(2, maxSalary);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BigDecimal current = rs.getBigDecimal("Salary");
                    lines.add(new RaiseLine(
                            rs.getInt("empID"),
                            rs.getString("Fname") + " " + rs.getString("Lname"),
                            current,
                            raised(current, percent)));
                }
            }
        }
        return lines;
    }

    @Override
    public int applyRaise(BigDecimal percent, BigDecimal minSalary, BigDecimal maxSalary) throws SQLException {
        checkRaise(percent, minSalary, maxSalary);
        String select = "SELECT empID, Salary FROM employees WHERE Salary >= ? AND Salary <= ? ORDER BY empID";
        String update = "UPDATE employees SET Salary = ? WHERE empID = ? AND Salary = ?";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int count = 0;
                try (PreparedStatement find = conn.prepareStatement(select);
                        PreparedStatement save = conn.prepareStatement(update)) {
                    find.setBigDecimal(1, minSalary);
                    find.setBigDecimal(2, maxSalary);
                    try (ResultSet rs = find.executeQuery()) {
                        while (rs.next()) {
                            int empId = rs.getInt("empID");
                            BigDecimal current = rs.getBigDecimal("Salary");
                            save.setBigDecimal(1, raised(current, percent));
                            save.setInt(2, empId);
                            save.setBigDecimal(3, current);
                            if (save.executeUpdate() != 1) {
                                throw new SQLException(
                                        "Could not update empID " + empId
                                                + ". The salary may have changed since the preview.");
                            }
                            count++;
                        }
                    }
                }
                conn.commit();
                return count;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public List<Division> listDivisions() throws SQLException {
        String sql = "SELECT divID, Name FROM division ORDER BY divID";
        List<Division> divisions = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Division division = new Division();
                division.setDivID(rs.getInt("divID"));
                division.setName(rs.getString("Name"));
                divisions.add(division);
            }
        }
        return divisions;
    }

    public List<JobTitle> listJobTitles() throws SQLException {
        String sql = "SELECT job_titleID, job_title FROM job_titles ORDER BY job_titleID";
        List<JobTitle> titles = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                titles.add(new JobTitle(rs.getInt("job_titleID"), rs.getString("job_title")));
            }
        }
        return titles;
    }

    public List<City> listCities() throws SQLException {
        String sql = "SELECT cityID, cityName FROM cities ORDER BY cityID";
        List<City> cities = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                cities.add(new City(rs.getInt("cityID"), rs.getString("cityName")));
            }
        }
        return cities;
    }

    public List<State> listStates() throws SQLException {
        String sql = "SELECT stateID, abbreviation FROM states ORDER BY stateID";
        List<State> states = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                states.add(new State(rs.getInt("stateID"), rs.getString("abbreviation")));
            }
        }
        return states;
    }

    private void validateNewEmployee(Employee employee) throws SQLException {
        if (employee == null) {
            throw new IllegalArgumentException("Employee is required.");
        }
        requireText(employee.getFirstName(), "First name");
        requireText(employee.getLastName(), "Last name");
        requireText(employee.getEmail(), "Email");
        if (employee.getEmail().indexOf('@') < 1 || !employee.getEmail().contains(".")) {
            throw new IllegalArgumentException("Email must look like name@company.com.");
        }
        if (employee.getHireDate() == null) {
            throw new IllegalArgumentException("Hire date is required.");
        }
        if (employee.getSalary() == null || employee.getSalary().signum() <= 0) {
            throw new IllegalArgumentException("Salary must be greater than 0.");
        }
        requireText(employee.getSsn(), "SSN");
        if (!employee.getSsn().matches("\\d{3}-\\d{2}-\\d{4}")) {
            throw new IllegalArgumentException("SSN must look like 111-22-3333.");
        }

        Demographics demographics = employee.getDemographics();
        if (demographics == null) {
            throw new IllegalArgumentException("Demographics are required.");
        }
        if (demographics.getDob() == null) {
            throw new IllegalArgumentException("Date of birth is required.");
        }
        if (!demographics.getDob().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Date of birth must be in the past.");
        }
        requireText(demographics.getMobilePhone(), "Phone");
        requireText(demographics.getEmergencyContactName(), "Emergency contact name");
        requireText(demographics.getEmergencyContactMobile(), "Emergency contact phone");

        Address address = employee.getAddress();
        if (address == null || address.getCity() == null || address.getState() == null) {
            throw new IllegalArgumentException("Address, city, and state are required.");
        }
        requireText(address.getStreet(), "Street");
        if (address.getZip() == null || !address.getZip().matches("\\d{5}(-\\d{4})?")) {
            throw new IllegalArgumentException("ZIP must be 5 digits, or 5 digits, a dash, and 4 digits.");
        }
        if (employee.getDivision() == null) {
            throw new IllegalArgumentException("Division is required.");
        }
        if (employee.getJobTitle() == null) {
            throw new IllegalArgumentException("Job title is required.");
        }

        if (!rowExists("SELECT 1 FROM cities WHERE cityID = ?", address.getCity().getCityID())) {
            throw new IllegalArgumentException("That city ID is not in the cities table. Choose one from the list.");
        }
        if (!rowExists("SELECT 1 FROM states WHERE stateID = ?", address.getState().getStateID())) {
            throw new IllegalArgumentException("That state ID is not in the states table. Choose one from the list.");
        }
        if (!rowExists("SELECT 1 FROM division WHERE divID = ?", employee.getDivision().getDivID())) {
            throw new IllegalArgumentException("That division ID is not in the division table. Choose one from the list.");
        }
        if (!rowExists("SELECT 1 FROM job_titles WHERE job_titleID = ?", employee.getJobTitle().getJobTitleID())) {
            throw new IllegalArgumentException(
                    "That job title ID is not in the job_titles table. Choose one from the list.");
        }
    }

    private void insertEmployee(Connection conn, Employee employee) throws SQLException {
        String sql = "INSERT INTO employees (empID, Fname, Lname, email, HireDate, Salary, SSN) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employee.getEmpID());
            ps.setString(2, employee.getFirstName().trim());
            ps.setString(3, employee.getLastName().trim());
            ps.setString(4, employee.getEmail().trim());
            ps.setDate(5, Date.valueOf(employee.getHireDate()));
            ps.setBigDecimal(6, employee.getSalary());
            ps.setString(7, employee.getSsn().trim());
            ps.executeUpdate();
        }
    }

    private void insertDemographics(Connection conn, Employee employee) throws SQLException {
        Demographics demographics = employee.getDemographics();
        String sql = "INSERT INTO demographics "
                + "(empID, DOB, mobilePhone, emergencyContactName, emergencyContactMobile) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employee.getEmpID());
            ps.setDate(2, Date.valueOf(demographics.getDob()));
            ps.setString(3, demographics.getMobilePhone().trim());
            ps.setString(4, demographics.getEmergencyContactName().trim());
            ps.setString(5, demographics.getEmergencyContactMobile().trim());
            ps.executeUpdate();
        }
    }

    private void insertAddress(Connection conn, Employee employee) throws SQLException {
        Address address = employee.getAddress();
        String sql = "INSERT INTO addresses (street, cityID, stateID, zip, empID) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, address.getStreet().trim());
            ps.setInt(2, address.getCity().getCityID());
            ps.setInt(3, address.getState().getStateID());
            ps.setString(4, address.getZip().trim());
            ps.setInt(5, employee.getEmpID());
            ps.executeUpdate();
        }
    }

    private void insertDivision(Connection conn, int empId, int divisionId) throws SQLException {
        String sql = "INSERT INTO employee_division (empid, divID) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, divisionId);
            ps.executeUpdate();
        }
    }

    private void insertJobTitle(Connection conn, int empId, int jobTitleId) throws SQLException {
        String sql = "INSERT INTO employee_job_titles (empID, job_titleID) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setInt(2, jobTitleId);
            ps.executeUpdate();
        }
    }

    private boolean rowExists(String sql, int id) throws SQLException {
        try (Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void checkRaise(BigDecimal percent, BigDecimal minSalary, BigDecimal maxSalary) {
        if (percent == null || minSalary == null || maxSalary == null) {
            throw new IllegalArgumentException("Percent, minimum salary, and maximum salary are required.");
        }
        if (percent.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Percent must be greater than 0. This action is a raise.");
        }
        if (percent.compareTo(new BigDecimal("100")) > 0) {
            throw new IllegalArgumentException("Percent cannot be more than 100.");
        }
        if (minSalary.signum() < 0 || maxSalary.signum() < 0) {
            throw new IllegalArgumentException("Salary range cannot be negative.");
        }
        if (minSalary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException("Minimum salary cannot be higher than maximum salary.");
        }
    }

    /** Salary * (1 + percent / 100), rounded to cents. */
    private static BigDecimal raised(BigDecimal salary, BigDecimal percent) {
        BigDecimal factor = BigDecimal.ONE.add(percent.divide(new BigDecimal("100"), 6, RoundingMode.HALF_UP));
        return salary.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    private static void requireText(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }
}
