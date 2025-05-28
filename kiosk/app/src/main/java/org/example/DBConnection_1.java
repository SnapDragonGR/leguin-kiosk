package org.example;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection_1 {
    private static final String URL = "jdbc:mysql://localhost:3306/mydb";
    private static final String USER =  "root";
    private static final String PASSWORD = "Renukoot123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            System.out.println("✅ Connected to DB: " + connection.getCatalog());
            System.out.println("✅ DB URL: " + connection.getMetaData().getURL());
        } catch (SQLException e) {
            System.err.println("❌ Failed to connect to DB");
            e.printStackTrace();
        }
    }

}
