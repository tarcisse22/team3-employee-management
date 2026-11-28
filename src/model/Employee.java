package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * One row of the employees table, plus the related data other tables hold
 * (address, demographics, job title, division). Those can be null until loaded.
 */
public class Employee {
    private int empID;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate hireDate;
    private BigDecimal salary;
    private String ssn;

    private Address address;
    private Demographics demographics;
    private JobTitle jobTitle;
    private Division division;

    public Employee() { }

    public Employee(int empID, String firstName, String lastName, String email,
                    LocalDate hireDate, BigDecimal salary, String ssn) {
        this.empID = empID;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.hireDate = hireDate;
        this.salary = salary;
        this.ssn = ssn;
    }

    public String getFullName() { return firstName + " " + lastName; }

    /** SSN with only the last 4 digits showing, for screens and reports. */
    public String getMaskedSsn() {
        if (ssn == null || ssn.length() < 4) return "***-**-****";
        return "***-**-" + ssn.substring(ssn.length() - 4);
    }

    public int getEmpID() { return empID; }
    public void setEmpID(int empID) { this.empID = empID; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }

    public BigDecimal getSalary() { return salary; }
    public void setSalary(BigDecimal salary) { this.salary = salary; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    public Address getAddress() { return address; }
    public void setAddress(Address address) { this.address = address; }

    public Demographics getDemographics() { return demographics; }
    public void setDemographics(Demographics demographics) { this.demographics = demographics; }

    public JobTitle getJobTitle() { return jobTitle; }
    public void setJobTitle(JobTitle jobTitle) { this.jobTitle = jobTitle; }

    public Division getDivision() { return division; }
    public void setDivision(Division division) { this.division = division; }

    /** Never prints the full SSN. */
    @Override
    public String toString() {
        return empID + "  " + getFullName() + "  " + email + "  SSN " + getMaskedSsn();
    }
}
