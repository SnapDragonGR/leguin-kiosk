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
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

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
	public void loadItemPics(String tableName, String itemName) {
		// Use the correct image column and name column
		String imageCol = tableName + "_image";
		String nameCol = tableName + "_name";
		String qry = "SELECT " + imageCol + " FROM " + tableName + " WHERE " + nameCol + " = ?";

		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(qry)) {
			ps.setString(1, itemName);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				Blob blob = rs.getBlob(imageCol);
				if (blob != null) {
        			String filename = "src/main/resources/images/" + 
                         itemName.toLowerCase().replace(" ", "-") + ".png";
					try (FileOutputStream fs = new FileOutputStream(filename)) {
						byte[] bf = blob.getBytes(1, (int) blob.length());
						fs.write(bf);
						System.out.println("Saved image for " + itemName);
					} catch (IOException e) {
						System.out.println(e);
					}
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

				Item item = new Item(
					id, name, swedishName, description, swedishDesc, price,
					dietRestriction, stock, 0, tableName);
				items.add(item);
			}
		} catch (SQLException e) {
			System.out.println("SQL Error: " + e.getMessage());
			System.out.println("Failed query was: " + query);
			e.printStackTrace();
		}

		return items;
	}

	public List<Map<String, Object>> getTableData(String tableName) throws SQLException {
		List<Map<String, Object>> rows = new ArrayList<>();
		try (ResultSet rs = getConnection()
			.createStatement()
			.executeQuery("SELECT * FROM " + tableName))
		{
			ResultSetMetaData meta = rs.getMetaData();
			int cols = meta.getColumnCount();

			while (rs.next()) {
				Map<String, Object> row = new HashMap<>();
				for (int i = 1; i <= cols; i++)
					row.put(meta.getColumnName(i), rs.getObject(i));
				rows.add(row);
			}
		}
		return rows;
	}

	public void editProduct(
		String table,
		String primaryKey,
		Object keyValue,
		Map<String, Object> updatedRow
	) throws SQLException {
		List<Object> values = new ArrayList<>();
		StringBuilder sql = new StringBuilder("UPDATE " + table + " SET ");

		for (Map.Entry<String, Object> entry : updatedRow.entrySet()) {
			if (entry.getKey() != primaryKey) {
				sql.append(entry.getKey()).append(" = ?, ");
				values.add(entry.getValue());
			}
		}
		sql.setLength(sql.length() - 2);
		sql.append("WHERE").append(primaryKey).append(" = ?");
		values.add(keyValue);
		try (PreparedStatement ps = getConnection().prepareStatement(sql.toString())) {
			for (int i = 0; i < values.size(); i++)
				ps.setObject(i + 1, values.get(i));
			ps.executeUpdate();
		}
	}

	public int addProduct(String tableName, Product product) {
		int generatedId = -1;

		try (Connection conn = getConnection()) {
			// Get column metadata for the target table
			List<String> tableColumns = getTableColumns(conn, tableName);

			if (tableColumns.isEmpty())
				throw new SQLException("Table " + tableName + " has no columns or does not exist");

			// Build SQL query with actual table columns
			StringBuilder columnsStr = new StringBuilder();
			StringBuilder valuesStr = new StringBuilder();

			// Map columns to product attributes - using the specific table prefix pattern
			Map<String, Object> productValues = new HashMap<>();
			mapProductAttributes(tableName, product, productValues);

			List<String> matchedColumns = new ArrayList<>();
			List<Object> paramValues = new ArrayList<>();

			// Find which product attributes exist in the table
			for (String column : tableColumns) {
				// Skip auto-increment ID columns
				if (column.equals(tableName + "_id"))
					continue;

				// Handle foreign key references appropriately
				if (column.endsWith("_id") && !column.startsWith(tableName)) {
					// For foreign keys, check if we have a related ID to set
					if (productValues.containsKey(column)) {
						matchedColumns.add(column);
						paramValues.add(productValues.get(column));
					}
					continue;
				}

				// Skip image columns unless explicitly provided
				if (column.contains("image") && !productValues.containsKey(column))
					continue;

				// Direct lookup for exact column matches based on table name
				if (productValues.containsKey(column)) {
					matchedColumns.add(column);
					paramValues.add(productValues.get(column));
				}
			}

			// Only proceed if we have columns to insert
			if (matchedColumns.isEmpty())
				throw new SQLException("No matching columns found for table: " + tableName);

			// Build the SQL statement
			for (int i = 0; i < matchedColumns.size(); i++) {
				columnsStr.append(matchedColumns.get(i));
				valuesStr.append("?");

				if (i < matchedColumns.size() - 1) {
					columnsStr.append(", ");
					valuesStr.append(", ");
				}
			}

			// Final SQL statement with RETURN_GENERATED_KEYS
			String sql = "INSERT INTO " + tableName + " (" + columnsStr + ") VALUES (" + valuesStr + ")";
			System.out.println("Executing SQL: " + sql);

			// Execute the prepared statement and get generated keys
			try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
				for (int i = 0; i < paramValues.size(); i++)
					setParameterValue(stmt, i + 1, paramValues.get(i));

				int rowsAffected = stmt.executeUpdate();
				System.out.println("Inserted " + rowsAffected + " row(s) into table: " + tableName);

				// Get the generated ID
				if (rowsAffected > 0) {
					try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
						if (generatedKeys.next())
							generatedId = generatedKeys.getInt(1);
					}
				}
			}
		} catch (SQLException e) {
			System.out.println("Error inserting product: " + e.getMessage());
			e.printStackTrace();
		}

		return generatedId;
	}

		private void setParameterValue(PreparedStatement stmt, int paramIndex, Object value) throws SQLException {
		if (value == null) {
			stmt.setNull(paramIndex, Types.NULL);
		} else if (value instanceof Integer) {
			stmt.setInt(paramIndex, (Integer) value);
		} else if (value instanceof Double) {
			stmt.setDouble(paramIndex, (Double) value);
		} else if (value instanceof Boolean) {
			// For handling kids_size and similar boolean flags
			stmt.setBoolean(paramIndex, (Boolean) value);
		} else if (value instanceof Byte[]) {
			// For image data
			stmt.setBytes(paramIndex, (byte[]) value);
		} else {
			stmt.setString(paramIndex, value.toString());
		}
	}

	/**
	 * Gets all column names for a specific table
	 */
	public List<String> getTableColumns(Connection conn, String tableName) throws SQLException {
		List<String> columns = new ArrayList<>();

		// Get column metadata
		try (Statement stmt = conn.createStatement();
			 ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName + " LIMIT 0")) {

			ResultSetMetaData meta = rs.getMetaData();
			int columnCount = meta.getColumnCount();

			for (int i = 1; i <= columnCount; i++) {
				columns.add(meta.getColumnName(i));
			}
		}

		return columns;
	}

	private void mapProductAttributes(String tableName, Product product, Map<String, Object> attributeMap) {
		// Start with basic mapping using the table prefix
		// For example, if tableName is "burger", we map to burger_name, burger_price, etc.
		attributeMap.put(tableName + "_name", product.getProductName());
		attributeMap.put(tableName + "_name_swedish", product.getProductSwedishName());
		attributeMap.put(tableName + "_price", product.getProductPrice());
		attributeMap.put(tableName + "_diet_restriction", product.getProductDietRestriction());
		attributeMap.put(tableName + "_stock", product.getProductStock());
		attributeMap.put(tableName + "_description", product.getProductDescription());
		attributeMap.put(tableName + "_description_swedish", product.getProductSwedishDescription());

		// Handle size field for appropriate tables
		if (Arrays.asList("drink", "fries", "nugget").contains(tableName)) {
			attributeMap.put(tableName + "_size", product.getProductSize());
		}

		// Handle kids_size fields for appropriate tables
		if (Arrays.asList("burger", "bread", "meat", "dessert", "meal").contains(tableName)) {
			// Convert the product's kids_size indicator to a proper TINYINT
			int kidsSize = product.isKidsSize() ? 1 : 0;
			attributeMap.put("kids_size_" + tableName, kidsSize);
		}

		// Handle specific foreign keys if provided
		// For example, burger has bread_id as a foreign key
		if (tableName.equals("burger") && product.getBreadId() > 0) {
			attributeMap.put("bread_id", product.getBreadId());
		}

		// Add any other relationship mappings that might be needed

		// Only add product ID if it's explicitly set (not default 0)
		if (product.getProductId() > 0) {
			attributeMap.put(tableName + "_id", product.getProductId());
		}
	}

	public void updateProductData(String table, String primaryKey, Object keyValue,
								  Map<String, Object> updatedRow) throws SQLException {
		StringBuilder sql = new StringBuilder("UPDATE " + table + " SET ");
		List<Object> values = new ArrayList<>();

		for (Map.Entry<String, Object> entry : updatedRow.entrySet()) {
			if (!entry.getKey().equals(primaryKey)) {
				sql.append(entry.getKey()).append(" = ?, ");
				values.add(entry.getValue());
			}
		}
		sql.setLength(sql.length() - 2); // remove trailing comma
		sql.append(" WHERE ").append(primaryKey).append(" = ?");
		values.add(keyValue);

		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql.toString())) {
			for (int i = 0; i < values.size(); i++) {
				ps.setObject(i + 1, values.get(i));
			}
			ps.executeUpdate();
		}
	}

	public void deleteProduct(String table, String primaryKey, Object keyValue) throws SQLException {
		String sql = "DELETE FROM " + table + " WHERE " + primaryKey + " = ?";

		try (Connection conn = getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setObject(1, keyValue);
			ps.executeUpdate();
		}
	}
}