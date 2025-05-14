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

    public List<String> getSearchRes(String searchText, String tableName) {
        List<String> results = new ArrayList<>();
        String columnName = "";  // Default column

        // set names for query in current table
        if (tableName.equals("burger")) {
            columnName = "burger_name";  //burger
        } else if (tableName.equals("fries")) {
            columnName = "fries_name";
        } else if (tableName.equals("drinks")) {
            columnName = "drink_name";
        }

        /* Logic for searching in swedish
        if (Babel.getLanguage == en)
        normal query....
        else
            if (tableName.equals("burger in swedish")) {
                columnName = "burger_name_swedish";  //burger
            } else if (tableName.equals("fries in swedish")) {
                columnName = "fries_swedish_name";
            } else if (tableName.equals("drinks in swedish")) {
                columnName = "drink_swedish_name";
            }
        */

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

    // load everything from 1 table and create object
    // TODO standardize db so everything loads
    public List<Item> loadObjects(String tableName) {
        List<Item> items = new ArrayList<>();
        String prefix;

        if (tableName.equals("fries")) {
            prefix = "fries";
        } else if (tableName.endsWith("s")) {
            prefix = tableName.substring(0, tableName.length() - 1);
        } else {
            prefix = tableName;
        }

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
            "FROM %2$s",
            prefix, tableName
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