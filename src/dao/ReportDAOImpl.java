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
 * MySQL version of ReportDAO. Reports owner fills these in.
 * For employee lists, reuse EmployeeDAOImpl.EMPLOYEE_SELECT and EmployeeDAOImpl.mapEmployee(rs).
 */
public class ReportDAOImpl implements ReportDAO {

    @Override
    public List<PayStatement> payHistory(int empID) throws SQLException {
        throw new UnsupportedOperationException("payHistory not written yet");
    }

    @Override
    public Map<String, BigDecimal> totalPayByJobTitle(YearMonth month) throws SQLException {
        throw new UnsupportedOperationException("totalPayByJobTitle not written yet");
    }

    @Override
    public Map<String, BigDecimal> totalPayByDivision(YearMonth month) throws SQLException {
        throw new UnsupportedOperationException("totalPayByDivision not written yet");
    }

    @Override
    public List<Employee> newHires(LocalDate from, LocalDate to) throws SQLException {
        throw new UnsupportedOperationException("newHires not written yet");
    }

    @Override
    public Map<String, List<Employee>> employeesByJobTitle() throws SQLException {
        throw new UnsupportedOperationException("employeesByJobTitle not written yet");
    }
}
