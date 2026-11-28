import db.DatabaseConnection;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("Connected to: " + conn.getCatalog());
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}