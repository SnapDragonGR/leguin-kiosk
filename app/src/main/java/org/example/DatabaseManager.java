package org.example;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Blob;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseManager {
    private final String url      = "jdbc:mysql://127.0.0.1:3306/leguin_kiosk";
    private final String user     = "root";
    private final String password = "newpassword";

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

    public List<String> getSearchRes(String searchText, String tableName) {
        List<String> results = new ArrayList<>();
        String columnName = "";


        if (tableName.equals("burger")) {
            columnName = "burger_name";
        } else if (tableName.equals("fries")) {
            columnName = "fries_name";
        } else if (tableName.equals("drink")) {
            columnName = "drink_name";
        }

        String query = "SELECT " + columnName + " FROM " + tableName + " WHERE " + columnName + " LIKE ?";

        // get the connection
        try (Connection conn = getConnection();
            PreparedStatement stmt = conn.prepareStatement(query)) {

            // Search text with wildcard
            stmt.setString(1, "%" + searchText + "%");
            ResultSet rs = stmt.executeQuery();

            // get results
            while (rs.next()) {
                results.add(rs.getString(columnName));
            }
        } catch (SQLException e) {
            e.printStackTrace();  // db errors
        }

        return results;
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

    // call this from admin panel to save pic in db
    public void saveItemPicToDb(String itemName, String tableName, String filepath) {
        // Update query to set image field for specific item
        String query = String.format(
            "UPDATE %s SET %s_image = ? WHERE %s_name = ?",
            tableName, tableName, tableName
        );

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            File givenFile = new File(filepath);

            if (!givenFile.exists()) {
                System.out.println("Error: File not found: " + filepath);
                return;
            }

            try (FileInputStream fin = new FileInputStream(givenFile)) {
                // Set the image data as a binary stream
                stmt.setBinaryStream(1, fin, givenFile.length());
                // Set the item name to identify which record to update
                stmt.setString(2, itemName);

                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("Successfully updated image for " + itemName);
                } else {
                    System.out.println("No item found with name: " + itemName);
                }
            } catch (IOException e) {
                System.out.println("Error reading image file: " + e.getMessage());
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Failed query was: " + query);
            e.printStackTrace();
        }
    }

    // load everything from 1 table and create object
    // TODO in drinks change "drink_swedish_description" to "drink_description_swedish"
    public List<Item> loadObjects(String tableName) {
        List<Item> items = new ArrayList<>();
        String prefix = tableName;

        // use description_swedish for all tables
        String swedishDescCol = "description_swedish";

        String query = String.format(
            "SELECT %1$s_id as id, " +
            "%1$s_name as name, " +
            "%1$s_name_swedish as swedish_name, " +
            "%1$s_description as description, " +
            "%1$s_%2$s as swedish_desc, " +
            "%1$s_price as price, " +
            "%1$s_diet_restriction as diet_restriction, " +
            "%1$s_stock as stock " +
            "FROM %3$s",
            prefix, swedishDescCol, tableName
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