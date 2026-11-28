import dao.EmployeeDAO;
import dao.EmployeeDAOImpl;

public class Main {
    public static void main(String[] args) throws Exception {
        EmployeeDAO dao = new EmployeeDAOImpl();
        int id = Integer.parseInt(args[0]);
        System.out.println(dao.findById(id)
                .map(e -> e + " | " + e.getJobTitle() + " | " + e.getDivision())
                .orElse("No employee with empID " + id));
    }
}