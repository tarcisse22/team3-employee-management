import dao.EmployeeDAOImpl;
import dao.UserDAOImpl;
import ui.LoginScreen;
import ui.MainMenu;

/** Starts the app: log in, then show the menu for that user's role. */
public class Main {
    public static void main(String[] args) {
        new LoginScreen(new UserDAOImpl()).show()
                .ifPresent(user -> new MainMenu(user, new EmployeeDAOImpl()).show());
    }
}
