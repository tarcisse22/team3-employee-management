package db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {
        Properties props = new Properties();

        // 1. Load the login details from db.properties (kept out of GitHub)
        try (FileInputStream in = new FileInputStream("db.properties")) {
            props.load(in);
        } catch (IOException e) {
            throw new SQLException("Could not read db.properties. Make sure it is in the project folder.", e);
        }

        // 2. Read each value by its key
        String url = props.getProperty("db.url");
        String user = props.getProperty("db.user");
        String password = props.getProperty("db.password");

        // 3. Open and return the connection
        return DriverManager.getConnection(url, user, password);
    }
}