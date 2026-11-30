
package dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.DatabaseConnection;
import model.Employee;
import model.PayStatement;

public class ReportDAOImpl implements ReportDAO {

    // Report 1: Employee pay history
    @Override
    public List<PayStatement> payHistory(int empID) throws SQLException {

        List<PayStatement> history = new ArrayList<>();

        String sql = "SELECT * FROM payroll WHERE empID = ? "
                   + "ORDER BY pay_date DESC, payID DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, empID);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Date payDate = rs.getDate("pay_date");

                    PayStatement pay = new PayStatement(
                        rs.getInt("payID"),
                        rs.getInt("empID"),
                        payDate == null ? null : payDate.toLocalDate(),
                        rs.getBigDecimal("earnings"),
                        rs.getBigDecimal("fed_tax"),
                        rs.getBigDecimal("fed_med"),
                        rs.getBigDecimal("fed_SS"),
                        rs.getBigDecimal("state_tax"),
                        rs.getBigDecimal("retire_401k"),
                        rs.getBigDecimal("health_care")
                    );

                    history.add(pay);
                }
            }
        }

        return history;
    }

    // Report 2: Total monthly pay by job title
    @Override
    public Map<String, BigDecimal> totalPayByJobTitle(
            YearMonth month) throws SQLException {

        Map<String, BigDecimal> totals = new LinkedHashMap<>();

        String sql = "SELECT jt.job_title, SUM(p.earnings) AS total_pay "
                   + "FROM payroll p "
                   + "JOIN employee_job_titles ejt ON p.empID = ejt.empID "
                   + "JOIN job_titles jt ON ejt.job_titleID = jt.job_titleID "
                   + "WHERE p.pay_date >= ? AND p.pay_date < ? "
                   + "GROUP BY jt.job_title "
                   + "ORDER BY jt.job_title";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.plusMonths(1).atDay(1)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.put(
                        rs.getString("job_title"),
                        rs.getBigDecimal("total_pay")
                    );
                }
            }
        }

        return totals;
    }

    // Report 3: Total monthly pay by division
    @Override
    public Map<String, BigDecimal> totalPayByDivision(
            YearMonth month) throws SQLException {

        Map<String, BigDecimal> totals = new LinkedHashMap<>();

        String sql = "SELECT d.Name AS division, SUM(p.earnings) AS total_pay "
                   + "FROM payroll p "
                   + "JOIN employee_division ed ON p.empID = ed.empid "
                   + "JOIN division d ON ed.divID = d.divID "
                   + "WHERE p.pay_date >= ? AND p.pay_date < ? "
                   + "GROUP BY d.Name "
                   + "ORDER BY d.Name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(month.atDay(1)));
            ps.setDate(2, Date.valueOf(month.plusMonths(1).atDay(1)));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    totals.put(
                        rs.getString("division"),
                        rs.getBigDecimal("total_pay")
                    );
                }
            }
        }

        return totals;
    }

    // Report 4: Employees hired within a date range
    @Override
    public List<Employee> newHires(
            LocalDate from, LocalDate to) throws SQLException {

        List<Employee> employees = new ArrayList<>();

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                "Start date cannot be after the end date."
            );
        }

        String sql = "SELECT empID, Fname, Lname, HireDate "
                   + "FROM employees "
                   + "WHERE HireDate BETWEEN ? AND ? "
                   + "ORDER BY HireDate ASC, empID ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(from));
            ps.setDate(2, Date.valueOf(to));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {

                    Employee employee = new Employee(
                        rs.getInt("empID"),
                        rs.getString("Fname"),
                        rs.getString("Lname"),
                        null,
                        rs.getDate("HireDate").toLocalDate(),
                        null,
                        null
                    );

                    employees.add(employee);
                }
            }
        }

        return employees;
    }

    // Report 5: Employees grouped by job title
    @Override
    public Map<String, List<Employee>> employeesByJobTitle()
            throws SQLException {

        Map<String, List<Employee>> groups = new LinkedHashMap<>();

        String sql = EmployeeDAOImpl.EMPLOYEE_SELECT
                   + "ORDER BY jt.job_title, e.Lname, e.Fname";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = EmployeeDAOImpl.mapEmployee(rs);

                String title = rs.getString("job_title");

                if (title == null) {
                    title = "Unassigned";
                }

                List<Employee> group = groups.computeIfAbsent(
                    title, key -> new ArrayList<>()
                );

                // Avoid duplicate employees within a job title
                if (group.stream().noneMatch(
                        e -> e.getEmpID() == employee.getEmpID())) {
                    group.add(employee);
                }
            }
        }

        return groups;
    }
}

