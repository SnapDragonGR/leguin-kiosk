package org.example;

import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.sql.*;
import java.util.*;

import org.example.*;

public class LoginManager {
	private static String hash(String s) {
		try {
			byte[] data = MessageDigest.getInstance("SHA-256")
				.digest(s.getBytes(StandardCharsets.UTF_8));
			/* Bob the String Builder */
			StringBuilder bob = new StringBuilder(new BigInteger(1, data).toString(16));
			while (bob.length() < 64)
				bob.insert(0, '0');
			return bob.toString();
		} catch (NoSuchAlgorithmException _e) {
			return "UNREACHABLE";
		}
	}

    public static boolean validate(String username, String password) {
        String query = """
			SELECT * FROM admin_table
			WHERE admin_username = ? AND admin_password = ?
		""";
        try (Connection conn = new DatabaseManager().getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, hash(username));
            stmt.setString(2, hash(password));
            return stmt.executeQuery().next();
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}