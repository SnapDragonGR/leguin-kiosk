package org.example.admin;

import org.example.DBConnection_1;
import java.sql.*;
import java.util.*;


public class LoginManager {

    public static boolean validate(String username, String password) {
        String query = "SELECT * FROM admin_table WHERE admin_username = ? AND admin_password = ?";
            try(Connection conn = DBConnection_1.getConnection();
                PreparedStatement stmt = conn.prepareStatement(query)) {

                stmt.setString(1, username);
                stmt.setString(2,password);

                ResultSet rs = stmt.executeQuery();

                return rs.next();
            } catch (SQLException e) {
                e.printStackTrace();
                return false;
            }
    }
}
