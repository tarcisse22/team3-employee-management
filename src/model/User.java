package model;

/**
 * A logged-in user. Subclasses decide what that user is allowed to do,
 * so the menus ask the user ("canEditEmployees()?") instead of checking roles everywhere.
 */
public abstract class User {
    private final int userID;
    private final String username;
    private final Integer empID;   // the employee this login belongs to (can be null for an admin-only account)

    protected User(int userID, String username, Integer empID) {
        this.userID = userID;
        this.username = username;
        this.empID = empID;
    }

    public int getUserID() { return userID; }
    public String getUsername() { return username; }
    public Integer getEmpID() { return empID; }

    public abstract Role getRole();

    /** Add, update, delete employees and apply raises. */
    public abstract boolean canEditEmployees();

    /** Search and view any employee, and run the HR-only reports. */
    public abstract boolean canViewAllEmployees();

    /** Builds the right subclass for a role read from the database. */
    public static User of(Role role, int userID, String username, Integer empID) {
        return role == Role.HR_ADMIN
                ? new HrAdmin(userID, username, empID)
                : new GeneralEmployee(userID, username, empID);
    }

    @Override
    public String toString() { return username + " (" + getRole() + ")"; }
}
