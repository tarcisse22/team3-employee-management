package ui;

import java.util.List;

import model.Employee;

public class SearchScreen {

    private static final String HEADER = "\n\nSearch employees by name, date of birth, social security number, or employee ID.\n";

    /**
     * Rows reserved for results on the live screen. Lower this if your terminal is
     * short.
     */
    private static final int LIVE_ROWS = 8;

    private static final String ROW_FORMAT = "%-6s %-22s %-28s %-20s %-16s %-11s%n";
    private static final int TABLE_WIDTH = 108;

    /** Initial empty screen. */
    public void show() {
        show("", List.of());
    }

    /** Live screen: redrawn after every keystroke, with a fixed layout. */
    public void show(String searchTerm, List<Employee> results) {
        ConsoleTools.clearScreen();
        System.out.println(HEADER);
        System.out.println("Search: " + searchTerm + "_\n"); // "_" acts as the cursor

        // Status line: always exactly one line, so nothing below it moves
        System.out.println(statusLine(searchTerm, results));
        System.out.println();

        // Table header + divider: always drawn
        printTableHeader();

        // Always exactly LIVE_ROWS lines, padded with blanks
        boolean hasResults = !searchTerm.isBlank();
        for (int i = 0; i < LIVE_ROWS; i++) {
            if (hasResults && i < results.size()) {
                printRow(results.get(i));
            } else {
                System.out.println();
            }
        }

        System.out.println("\n[Enter] confirm   [Backspace] delete   [Ctrl+C] cancel");
        System.out.flush();
    }

    public void showResults(String searchTerm, List<Employee> results) {
        ConsoleTools.clearScreen();
        System.out.println("\n\nResults for \"" + searchTerm + "\"\n");
        if (results.isEmpty()) {
            System.out.println("No employees found.");
        } else {
            printTableHeader();
            for (Employee e : results)
                printRow(e);
            System.out.println("\n" + results.size() + " result(s)");
        }
        System.out.flush();
    }

    // ---- helpers ----

    private String statusLine(String searchTerm, List<Employee> results) {
        if (searchTerm.isBlank()) {
            return "Start typing to search...";
        }
        if (results.isEmpty()) {
            return "No employees found.";
        }
        if (results.size() > LIVE_ROWS) {
            return "Showing " + LIVE_ROWS + " of " + results.size()
                    + " results (keep typing to narrow down)";
        }
        return results.size() + " result(s)";
    }

    private void printTableHeader() {
        System.out.printf(ROW_FORMAT, "ID", "Name", "Email", "Job Title", "Division", "SSN");
        System.out.println("-".repeat(TABLE_WIDTH));
    }

    private void printRow(Employee e) {
        System.out.printf(ROW_FORMAT,
                e.getEmpID(),
                truncate(e.getFirstName() + " " + e.getLastName(), 22),
                truncate(nullToDash(e.getEmail()), 28),
                truncate(e.getJobTitle() == null ? "-" : e.getJobTitle().getTitle(), 20),
                truncate(e.getDivision() == null ? "-" : e.getDivision().getName(), 16),
                maskSsn(e.getSsn()));
    }

    private static String maskSsn(String ssn) {
        if (ssn == null)
            return "-";
        String digits = ssn.replaceAll("\\D", "");
        return digits.length() < 4 ? "***" : "***-**-" + digits.substring(digits.length() - 4);
    }

    private static String nullToDash(String s) {
        return s == null || s.isBlank() ? "-" : s;
    }

    private static String truncate(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}