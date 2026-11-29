package model;

/** HR admin: full create/read/update/delete access to all employee data. */
public class HrAdmin extends User {

    public HrAdmin(int userID, String username, Integer empID) {
        super(userID, username, empID);
    }

    @Override public Role getRole() { return Role.HR_ADMIN; }
    @Override public boolean canEditEmployees() { return true; }
    @Override public boolean canViewAllEmployees() { return true; }
}
