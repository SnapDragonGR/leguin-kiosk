package org.example.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.DBConnection_1;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ViewProductController {
    private static final Logger LOGGER = Logger.getLogger(ViewProductController.class.getName());

    @FXML private TableView<Product_1> productTable;
    @FXML private TableColumn<Product_1, Integer> idColumn;
    @FXML private TableColumn<Product_1, String> nameColumn;
    @FXML private ChoiceBox<String> productChoice;
    @FXML private Button backPage;
    @FXML private Label labelId, labelName,labelSwedishname,labelPrice,labelStock,labelKidsize,labelDiet,labelDescription,labelSwedishdescription;

    private static final boolean USE_DATABASE = true;

    // Cache for table configurations to avoid repeated database calls
    private final Map<String, TableColumnConfig> tableConfigCache = new HashMap<>();

    // Available tables in the database (will be populated dynamically)
    private Set<String> availableTables = new HashSet<>();

    @FXML
    public void initialize() {
        LOGGER.info("ViewProductController initializing...");

        setupTableColumns();
        loadAvailableTables();
        setupProductChoiceBox();
        setupRowClickListener();
        setupBackButton();

        // Load initial data
        loadInitialData();
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));
    }

    private void setupBackButton() {
        backPage.setOnAction(e -> ((Stage) backPage.getScene().getWindow()).close());
    }

    private void loadAvailableTables() {
        if (!USE_DATABASE) {
            // Fallback to hardcoded list for mock data
            availableTables = Set.of(
                    "bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
                    "drink", "fries", "meal", "meal_burger", "meal_drink", "meal_fries",
                    "meal_nugget", "meal_sauce", "meat", "nugget", "sauce", "vegetable"
            );
            return;
        }

        try (Connection connection = DBConnection_1.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();
            try (ResultSet tables = metaData.getTables(connection.getCatalog(),null,"%", new String[]{"TABLE"})) {
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    // Filter out system tables and only include relevant product tables
                    if (!tableName.equals("admin_table") && !tableName.equals("cart") &&
                            !tableName.equals("translations") && !tableName.equals("coupon")) {
                        availableTables.add(tableName);
                    }
                }
            }
            LOGGER.info("Found " + availableTables.size() + " available tables: " + availableTables);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Failed to load available tables from database", e);
            // Fallback to hardcoded list
            availableTables = Set.of(
                    "bread", "burger", "drink", "fries", "meal", "meat", "nugget", "sauce", "vegetable"
            );
        }
    }

    private void loadInitialData() {
        if (USE_DATABASE && isDatabaseAvailable()) {
            LOGGER.info("Database connection successful!");
            loadProductData("burger");
        } else {
            LOGGER.warning("Database not available - using mock data");
            loadProductData("burger");
        }
    }

    private boolean isDatabaseAvailable() {
        try (Connection testConnection = DBConnection_1.getConnection()) {
            return testConnection != null && !testConnection.isClosed();
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Database connection test failed", e);
            return false;
        }
    }

    private void setupProductChoiceBox() {
        productChoice.getItems().addAll(availableTables);
        // Set default value to burger if available, otherwise first available table
        String defaultTable = availableTables.contains("burger") ? "burger" :
                availableTables.iterator().next();
        productChoice.setValue(defaultTable);

        productChoice.setOnAction(e -> {
            String selectedTable = productChoice.getValue();
            if (selectedTable != null) {
                LOGGER.info("Selected table: " + selectedTable);
                loadProductData(selectedTable);
            }
        });
    }

    private void loadProductData(String tableName) {
        if (!isValidTableName(tableName)) {
            showErrorAlert("Invalid Selection", "Please select a valid product category.");
            return;
        }

        try {
            ObservableList<Product_1> products;

            if (USE_DATABASE && isDatabaseAvailable()) {
                products = loadFromDatabase(tableName);
            } else {
                products = null;
            }

            productTable.setItems(products);
            LOGGER.info("Successfully loaded " + products.size() + " products from " + tableName);

        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load product data for table: " + tableName, e);
            showErrorAlert("Data Loading Error",
                    "Failed to load product data. Please try again or contact support.");
        }
    }

    private boolean isValidTableName(String tableName) {
        return tableName != null && availableTables.contains(tableName);
    }

    private TableColumnConfig getTableConfig(String tableName) throws SQLException {
        // Check cache first
        if (tableConfigCache.containsKey(tableName)) {
            return tableConfigCache.get(tableName);
        }

        // Dynamically discover column structure
        TableColumnConfig config = discoverTableStructure(tableName);
        tableConfigCache.put(tableName, config);
        return config;
    }

    private TableColumnConfig discoverTableStructure(String tableName) throws SQLException {
        try (Connection connection = DBConnection_1.getConnection()) {
            DatabaseMetaData metaData = connection.getMetaData();

            String idColumn = null;
            String nameColumn = null;
            String swedishNameColumn = null;
            String priceColumn = null;
            String dietRestrictionColumn = null;
            String stockColumn = null;
            String descriptionColumn = null;
            String swedishDescriptionColumn = null;
            String sizeColumn = null;

            try (ResultSet columns = metaData.getColumns(null, null, tableName, "%")) {
                while (columns.next()) {
                    String columnName = columns.getString("COLUMN_NAME").toLowerCase();

                    // Dynamic pattern matching for column types
                    if (columnName.endsWith("_id") && idColumn == null) {
                        idColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("name") && !columnName.contains("swedish") && nameColumn == null) {
                        nameColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("name") && columnName.contains("swedish") && swedishNameColumn == null) {
                        swedishNameColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("price") && priceColumn == null) {
                        priceColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("diet") && dietRestrictionColumn == null) {
                        dietRestrictionColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("stock") && stockColumn == null) {
                        stockColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("description") && !columnName.contains("swedish") && descriptionColumn == null) {
                        descriptionColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("description") && columnName.contains("swedish") && swedishDescriptionColumn == null) {
                        swedishDescriptionColumn = columns.getString("COLUMN_NAME");
                    } else if (columnName.contains("size") && sizeColumn == null) {
                        sizeColumn = columns.getString("COLUMN_NAME");
                    }
                }
            }

            return new TableColumnConfig(idColumn, nameColumn, swedishNameColumn, priceColumn,
                    dietRestrictionColumn, stockColumn, descriptionColumn,
                    swedishDescriptionColumn, sizeColumn);
        }
    }

    private ObservableList<Product_1> loadFromDatabase(String tableName) throws SQLException {
        LOGGER.info("Loading data from database table: " + tableName);
        ObservableList<Product_1> products = FXCollections.observableArrayList();

        TableColumnConfig config = getTableConfig(tableName);

        // Build dynamic SQL query based on available columns
        StringBuilder sqlBuilder = new StringBuilder("SELECT ");
        List<String> selectColumns = new ArrayList<>();

        if (config.idColumn != null) selectColumns.add(config.idColumn);
        if (config.nameColumn != null) selectColumns.add(config.nameColumn);
        if (config.swedishNameColumn != null) selectColumns.add(config.swedishNameColumn);
        if (config.priceColumn != null) selectColumns.add(config.priceColumn);
        if (config.dietRestrictionColumn != null) selectColumns.add(config.dietRestrictionColumn);
        if (config.stockColumn != null) selectColumns.add(config.stockColumn);
        if (config.descriptionColumn != null) selectColumns.add(config.descriptionColumn);
        if (config.swedishDescriptionColumn != null) selectColumns.add(config.swedishDescriptionColumn);
        if (config.sizeColumn != null) selectColumns.add(config.sizeColumn);

        if (selectColumns.isEmpty()) {
            sqlBuilder.append("*");
        } else {
            sqlBuilder.append(String.join(", ", selectColumns));
        }

        sqlBuilder.append(" FROM ").append(tableName);
        String sql = sqlBuilder.toString();

        try (Connection connection = DBConnection_1.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            LOGGER.info("Connected to catalog: " + connection.getCatalog());
            LOGGER.info("Connected to schema: " + connection.getSchema());

            while (rs.next()) {
                try {
                    Product_1 product = createProductFromResultSet(rs, config);
                    products.add(product);
                } catch (SQLException e) {
                    LOGGER.log(Level.WARNING, "Error reading data for a row in table " + tableName, e);
                    // Continue with next row
                }
            }
        }

        return products;
    }


    private Product_1 createProductFromResultSet(ResultSet rs, TableColumnConfig config) throws SQLException {
        return new Product_1(
                config.idColumn != null ? rs.getInt(config.idColumn) : 0,
                config.nameColumn != null ? rs.getString(config.nameColumn) : "N/A",
                config.swedishNameColumn != null ? rs.getString(config.swedishNameColumn) : "N/A",
                config.priceColumn != null ? rs.getDouble(config.priceColumn) : 0.0,
                config.dietRestrictionColumn != null ? rs.getString(config.dietRestrictionColumn) : "",
                config.stockColumn != null ? rs.getInt(config.stockColumn) : 0,
                config.descriptionColumn != null ? rs.getString(config.descriptionColumn) : "",
                config.sizeColumn != null ? rs.getString(config.sizeColumn) : "",
                config.swedishDescriptionColumn != null ? rs.getString(config.swedishDescriptionColumn) : ""
        );
    }

    private Product_1 createProductFromMap(Map<String, Object> row) {
        return new Product_1(
                getIntValue(row, "productId"),
                getStringValue(row, "productName"),
                getStringValue(row, "productSwedishName"),
                getDoubleValue(row, "productPrice"),
                getStringValue(row, "productDietRestriction"),
                getIntValue(row, "productStock"),
                getStringValue(row, "productDescription"),
                getStringValue(row, "productSize"),
                getStringValue(row, "productSwedishDescription")
        );
    }

    // Helper methods for safe type conversion
    private int getIntValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private double getDoubleValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value instanceof Number ? ((Number) value).doubleValue() : 0.0;
    }

    private String getStringValue(Map<String, Object> row, String key) {
        Object value = row.get(key);
        return value != null ? value.toString() : "";
    }

    private void setupRowClickListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                labelId.setText(String.valueOf(newSel.getProductId()));
                labelName.setText(newSel.getProductName());
                labelSwedishname.setText(newSel.getProductSwedishName());
                labelPrice.setText(String.valueOf(newSel.getProductPrice()));
                labelStock.setText(String.valueOf(newSel.getProductStock()));
                labelKidsize.setText(newSel.isKidsSize() ? "Yes" : "No");
                labelDiet.setText(newSel.getProductDietRestriction());
                labelDescription.setText(newSel.getProductDescription());
                labelSwedishdescription.setText(newSel.getProductSwedishDescription());
            } else {
                labelId.setText("");
                labelName.setText("");
                labelSwedishname.setText("");
                labelPrice.setText("");
                labelStock.setText("");
                labelKidsize.setText("");
                labelDiet.setText("");
                labelDescription.setText("");
                labelSwedishdescription.setText("");
            }
        });
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Configuration class to hold column mappings
    private static class TableColumnConfig {
        final String idColumn;
        final String nameColumn;
        final String swedishNameColumn;
        final String priceColumn;
        final String dietRestrictionColumn;
        final String stockColumn;
        final String descriptionColumn;
        final String swedishDescriptionColumn;
        final String sizeColumn;

        public TableColumnConfig(String idColumn, String nameColumn, String swedishNameColumn,
                                 String priceColumn, String dietRestrictionColumn, String stockColumn,
                                 String descriptionColumn, String swedishDescriptionColumn, String sizeColumn) {
            this.idColumn = idColumn;
            this.nameColumn = nameColumn;
            this.swedishNameColumn = swedishNameColumn;
            this.priceColumn = priceColumn;
            this.dietRestrictionColumn = dietRestrictionColumn;
            this.stockColumn = stockColumn;
            this.descriptionColumn = descriptionColumn;
            this.swedishDescriptionColumn = swedishDescriptionColumn;
            this.sizeColumn = sizeColumn;
        }
    }
}