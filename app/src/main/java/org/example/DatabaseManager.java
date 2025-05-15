package org.example;

import java.io.*;
import java.sql.*;
import java.util.*;

public class DatabaseManager {
    private final String
		url = String.format("jdbc:mysql://127.0.0.1:3306/%s",
			getenvOr("LEGUIN_DB", "mydb")),
		user = getenvOr("LEGUIN_USER", "root"),
		password = getenvOr("LEGUIN_PASSWD", "");

	private String getenvOr(String envvar, String dflt) {
		return Optional.ofNullable(System.getenv(envvar)).orElse(dflt);
	}

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public String getConnectionStatus() {
        try (Connection conn = getConnection()) {
            return "Driver found and connected to mydb";
        } catch (SQLException e) {
            return "DB error: " + e.getMessage();
        }
    }

    public Set<String> getTableNames() {
        Set<String> tables = new HashSet<>();
        try (Connection conn = getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            try (ResultSet rs = md.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    tables.add(rs.getString("TABLE_NAME").toLowerCase());
                }
            }
        } catch (SQLException e) {
            // ignore
        }
        return tables;
    }

    // Load pictures for items from database and save it to local directory as png
    // Pictures stored as BLOB in db
    public void loadItemPics(String tableName, String columName, String itemID) {
        String qry = "SELECT Pic FROM " + tableName + " WHERE " + tableName + "_id = " + itemID;

        try (Connection conn = getConnection();
            PreparedStatement ps = conn.prepareStatement(qry);
            ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String filename = "src/main/resources/images/test.png"; // save image on local disk as
                //String filename = "src/main/resources/images/" + itemN + ".png";

                try (FileOutputStream fs = new FileOutputStream(filename)) {
                    Blob blob = rs.getBlob("Data"); // get BLOB of item (essentialy the bytes of img)
                    int length = (int) blob.length(); // no. of bytes in blob

                    byte[] bf = blob.getBytes(1, length); // get binary data from blob, save it in array

                    fs.write(bf, 0, length);  // write file on outp stream, create image in filesystem
                } catch (IOException e) {
                    System.out.println(e);
                }
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

	public void saveItemPicToDB(String itemName, String tableName, String filepath) {
		String query = String.format(
			"UPDATE %s SET %s_image = ? WHERE %s_name = ?",
			tableName, tableName, tableName
		);

		try (Connection conn = getConnection();
		     PreparedStatement stmt = conn.prepareStatement(query)) {
			File givenFile = new File(filepath);
			if (!givenFile.exists()) {
				System.err.println("File not found: " + filepath);
				return;
			}

            try (FileInputStream fin = new FileInputStream(givenFile)) {
                // Set the image data as a binary stream
                stmt.setBinaryStream(1, fin, givenFile.length());
                // Set the item name to identify which record to update
                stmt.setString(2, itemName);

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.err.println("Successfully updated image for: " + itemName);
                } else {
                    System.err.println("No item found with name: " + itemName);
                }
            } catch (IOException e) {
                System.err.println("Error reading image file: " + e.getMessage());
            }
		} catch (SQLException e) {
			System.err.println("Database error: " + e.getMessage());
			System.err.println("Failed query: " + query);
			e.printStackTrace();
		}
	}

    // load everything from 1 table and create object
    // TODO standardize db so everything loads
    public List<Item> loadObjects(String tableName) {
        List<Item> items = new ArrayList<>();

        // change when db fixed
        String query = String.format(
            "SELECT %1$s_id as id, " +
            "%1$s_name as name, " +
            "%1$s_name_swedish as swedish_name, " +
            "%1$s_description as description, " +
            "%1$s_description_swedish as swedish_desc, " +
            "%1$s_price as price, " +
            "%1$s_diet_restriction as diet_restriction, " +
            "%1$s_stock as stock " +
            "FROM %1$s",
            tableName
        );

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("name");
                String swedishName = rs.getString("swedish_name");
                String description = rs.getString("description");
                String swedishDesc = rs.getString("swedish_desc");
                int price = rs.getInt("price");
                String dietRestriction = rs.getString("diet_restriction");
                int stock = rs.getInt("stock");

                Item item = new Item(id, name, swedishName, description,
                                   swedishDesc, price, dietRestriction,
                                   stock, 0);
                items.add(item);
            }
        } catch (SQLException e) {
            System.out.println("SQL Error: " + e.getMessage());
            System.out.println("Failed query was: " + query);
            e.printStackTrace();
        }

        return items;
    }
}