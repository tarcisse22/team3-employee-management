package model;

/** General employee: can only view their own pay and demographic data. */
public class GeneralEmployee extends User {

    public GeneralEmployee(int userID, String username, Integer empID) {
        super(userID, username, empID);
    }

    @Override public Role getRole() { return Role.EMPLOYEE; }
    @Override public boolean canEditEmployees() { return false; }
    @Override public boolean canViewAllEmployees() { return false; }
}
