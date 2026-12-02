package ui;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import dao.EmployeeDAOImpl;
import model.Address;
import model.City;
import model.Demographics;
import model.Division;
import model.Employee;
import model.JobTitle;
import model.State;

/** HR admin screen: add one employee. empID comes from EmployeeDAO.nextEmpId. */
public class AddEmployeeScreen {

    private final EmployeeDAOImpl dao;

    public AddEmployeeScreen(EmployeeDAOImpl dao) {
        this.dao = dao;
    }

    public void show() {
        ConsoleTools.clearScreen();
        System.out.println("\n=== Add a new employee ===");
        System.out.println("The employee ID is assigned from the highest existing ID. You do not type it.\n");

        try {
            List<City> cities = dao.listCities();
            List<State> states = dao.listStates();
            if (cities.isEmpty() || states.isEmpty()) {
                System.out.println("The cities or states table is empty, so an address cannot be saved.");
                System.out.println("From this project folder, run:");
                System.out.println("  mysql -u root -p employeeData < sql/cities_states.sql");
                ConsoleInput.readLine("Press Enter to continue...");
                return;
            }

            String first = askText("First name: ");
            String last = askText("Last name: ");
            String email = askEmail();
            LocalDate hireDate = askDate("Hire date");
            BigDecimal salary = askSalary();
            String ssn = askSsn();
            LocalDate dob = askDob();
            String phone = askText("Phone: ");
            String emergencyName = askText("Emergency contact name: ");
            String emergencyPhone = askText("Emergency contact phone: ");
            String street = askText("Street: ");
            printCities(cities);
            int cityId = askId("City ID: ", "city");
            printStates(states);
            int stateId = askId("State ID: ", "state");
            String zip = askZip();
            printDivisions(dao.listDivisions());
            int divisionId = askId("Division ID: ", "division");
            printJobTitles(dao.listJobTitles());
            int jobTitleId = askId("Job title ID: ", "job title");

            System.out.println();
            System.out.println(first + " " + last + "  salary " + salary);
            String answer = ConsoleInput.readLine("Save this employee? Type yes to save: ");
            if (!"yes".equalsIgnoreCase(answer)) {
                System.out.println("Add cancelled. Nothing was saved.");
                ConsoleInput.readLine("Press Enter to continue...");
                return;
            }

            Employee employee = new Employee(0, first, last, email, hireDate, salary, ssn);
            employee.setDemographics(new Demographics(0, dob, phone, emergencyName, emergencyPhone));
            City city = new City();
            city.setCityID(cityId);
            State state = new State();
            state.setStateID(stateId);
            employee.setAddress(new Address(0, 0, street, city, state, zip));
            Division division = new Division();
            division.setDivID(divisionId);
            employee.setDivision(division);
            employee.setJobTitle(new JobTitle(jobTitleId, ""));

            int empId = dao.add(employee);
            System.out.println("Employee added. New empID: " + empId);
        } catch (IllegalArgumentException ex) {
            System.out.println(ex.getMessage());
            System.out.println("Nothing was saved.");
        } catch (SQLException ex) {
            System.out.println("Database error: " + ex.getMessage());
            System.out.println("Nothing was saved.");
        }
        ConsoleInput.readLine("Press Enter to continue...");
    }

    private void printCities(List<City> cities) {
        System.out.println("Cities:");
        for (City city : cities) {
            System.out.println("  " + city.getCityID() + "  " + city.getCityName());
        }
    }

    private void printStates(List<State> states) {
        System.out.println("States:");
        for (State state : states) {
            System.out.println("  " + state.getStateID() + "  " + state.getAbbreviation());
        }
    }

    private void printDivisions(List<Division> divisions) {
        System.out.println("Divisions:");
        for (Division division : divisions) {
            System.out.println("  " + division.getDivID() + "  " + division.getName());
        }
    }

    private void printJobTitles(List<JobTitle> titles) {
        System.out.println("Job titles:");
        for (JobTitle title : titles) {
            System.out.println("  " + title.getJobTitleID() + "  " + title.getTitle());
        }
    }

    private String askText(String prompt) {
        while (true) {
            String value = ConsoleInput.readLine(prompt);
            if (value != null && !value.isBlank()) {
                return value.trim();
            }
            System.out.println("  That value is required.");
        }
    }

    private String askEmail() {
        while (true) {
            String value = askText("Email: ");
            if (value.indexOf('@') >= 1 && value.contains(".") && !value.contains(" ")) {
                return value;
            }
            System.out.println("  Email must look like name@company.com.");
        }
    }

    private LocalDate askDate(String label) {
        while (true) {
            String value = ConsoleInput.readLine(label + " (yyyy-MM-dd): ");
            try {
                return LocalDate.parse(value.trim());
            } catch (DateTimeParseException ex) {
                System.out.println("  Use yyyy-MM-dd, for example 2026-11-24.");
            }
        }
    }

    private LocalDate askDob() {
        while (true) {
            LocalDate dob = askDate("Date of birth");
            if (dob.isBefore(LocalDate.now())) {
                return dob;
            }
            System.out.println("  Date of birth must be in the past.");
        }
    }

    private BigDecimal askSalary() {
        while (true) {
            String value = ConsoleInput.readLine("Salary: ");
            try {
                BigDecimal salary = new BigDecimal(value.trim().replace(",", "")).setScale(2, RoundingMode.HALF_UP);
                if (salary.signum() > 0) {
                    return salary;
                }
            } catch (NumberFormatException | ArithmeticException ignored) {
            }
            System.out.println("  Salary must be a number greater than 0.");
        }
    }

    private String askSsn() {
        while (true) {
            String value = ConsoleInput.readLine("SSN: ");
            if (value != null && value.trim().matches("\\d{3}-\\d{2}-\\d{4}")) {
                return value.trim();
            }
            System.out.println("  SSN must look like 111-22-3333.");
        }
    }

    private String askZip() {
        while (true) {
            String value = ConsoleInput.readLine("ZIP: ");
            if (value != null && value.trim().matches("\\d{5}(-\\d{4})?")) {
                return value.trim();
            }
            System.out.println("  ZIP must be 5 digits, or 5 digits, a dash, and 4 digits.");
        }
    }

    private int askId(String prompt, String label) {
        while (true) {
            String value = ConsoleInput.readLine(prompt);
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException ex) {
                System.out.println("  Enter the " + label + " ID from the list.");
            }
        }
    }
}
