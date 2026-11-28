package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** One row of the payroll table: a single pay statement for one employee. */
public class PayStatement {
    private int payID;
    private int empID;
    private LocalDate payDate;
    private BigDecimal earnings;
    private BigDecimal fedTax;
    private BigDecimal fedMed;
    private BigDecimal fedSS;
    private BigDecimal stateTax;
    private BigDecimal retire401k;
    private BigDecimal healthCare;

    public PayStatement() { }

    public PayStatement(int payID, int empID, LocalDate payDate, BigDecimal earnings,
                        BigDecimal fedTax, BigDecimal fedMed, BigDecimal fedSS,
                        BigDecimal stateTax, BigDecimal retire401k, BigDecimal healthCare) {
        this.payID = payID;
        this.empID = empID;
        this.payDate = payDate;
        this.earnings = earnings;
        this.fedTax = fedTax;
        this.fedMed = fedMed;
        this.fedSS = fedSS;
        this.stateTax = stateTax;
        this.retire401k = retire401k;
        this.healthCare = healthCare;
    }

    /** Earnings minus every deduction. Missing (NULL) amounts count as 0. */
    public BigDecimal getNetPay() {
        return orZero(earnings)
                .subtract(orZero(fedTax)).subtract(orZero(fedMed)).subtract(orZero(fedSS))
                .subtract(orZero(stateTax)).subtract(orZero(retire401k)).subtract(orZero(healthCare));
    }

    private static BigDecimal orZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    public int getPayID() { return payID; }
    public void setPayID(int payID) { this.payID = payID; }

    public int getEmpID() { return empID; }
    public void setEmpID(int empID) { this.empID = empID; }

    public LocalDate getPayDate() { return payDate; }
    public void setPayDate(LocalDate payDate) { this.payDate = payDate; }

    public BigDecimal getEarnings() { return earnings; }
    public void setEarnings(BigDecimal earnings) { this.earnings = earnings; }

    public BigDecimal getFedTax() { return fedTax; }
    public void setFedTax(BigDecimal fedTax) { this.fedTax = fedTax; }

    public BigDecimal getFedMed() { return fedMed; }
    public void setFedMed(BigDecimal fedMed) { this.fedMed = fedMed; }

    public BigDecimal getFedSS() { return fedSS; }
    public void setFedSS(BigDecimal fedSS) { this.fedSS = fedSS; }

    public BigDecimal getStateTax() { return stateTax; }
    public void setStateTax(BigDecimal stateTax) { this.stateTax = stateTax; }

    public BigDecimal getRetire401k() { return retire401k; }
    public void setRetire401k(BigDecimal retire401k) { this.retire401k = retire401k; }

    public BigDecimal getHealthCare() { return healthCare; }
    public void setHealthCare(BigDecimal healthCare) { this.healthCare = healthCare; }

    @Override
    public String toString() {
        return payDate + "  earnings " + earnings + "  net " + getNetPay();
    }
}
