package org.example;

import java.sql.*;
import java.util.*;

import org.example.*;

public class LoginManager {
    public static boolean validate(String username, String password) {
        String query = """
			SELECT * FROM admin_table
			WHERE admin_username = ? AND admin_password = ?
		""";
        try (Connection conn = new DatabaseManager().getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2,password);

            return stmt.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}