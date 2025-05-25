package org.example.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.DBConnection_1;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class ViewProductController {

    @FXML
    private TableView<Product_1> productTable;
    @FXML private TableColumn<Product_1, Integer> idColumn;
    @FXML private TableColumn<Product_1, String> nameColumn;
    @FXML private ChoiceBox<String> productChoice;
    @FXML private Button backPage;
    @FXML private Label labelId, labelName;

    // Keeping ProductService as fallback
    private final ProductService_1 productService = new ProductService_1();

    // Flag to control whether to use DB or mock data
    private static final boolean USE_DATABASE = true; // Set to true to use real database

    @FXML
    public void initialize() {
        System.out.println("ViewProductController initializing...");

        idColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));

        setupProductChoiceBox();
        setupRowClickListener();

        // Test database connection before using it
        if (USE_DATABASE) {
            try (Connection testConnection = DBConnection_1.getConnection()) {
                if (testConnection != null && !testConnection.isClosed()) {
                    System.out.println("Database connection successful!");
                    loadTableDataFromDB("burger");
                } else {
                    System.err.println("Database connection failed - falling back to mock data");
                    loadTableDataFromService("burger");
                }
            } catch (SQLException e) {
                System.err.println("Database connection error: " + e.getMessage());
                e.printStackTrace();
                loadTableDataFromService("burger");
            }
        } else {
            loadTableDataFromService("burger");
        }

        backPage.setOnAction(e -> ((Stage) backPage.getScene().getWindow()).close());
    }

    private void setupProductChoiceBox() {
        productChoice.getItems().addAll(
                "bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
                "drinks", "fries", "meal", "meal_burger", "meal_drinks", "meal_fries",
                "meal_nugget", "meal_sauce", "meat", "nuggets", "sauce", "vegetable"
        );
        productChoice.setValue("burger");
        productChoice.setOnAction(e -> {
            String selectedTable = productChoice.getValue();
            System.out.println("Selected table: " + selectedTable);

            if (USE_DATABASE) {
                try {
                    loadTableDataFromDB(selectedTable);
                } catch (SQLException ex) {
                    System.err.println("Error loading from database: " + ex.getMessage());
                    ex.printStackTrace();
                    loadTableDataFromService(selectedTable);
                }
            } else {
                loadTableDataFromService(selectedTable);
            }
        });
    }

    private void loadTableDataFromDB(String tableName) throws SQLException {
        System.out.println("Loading data from DB table: " + tableName);
        ObservableList<Product_1> products = FXCollections.observableArrayList();

        try (Connection connection = DBConnection_1.getConnection();
             PreparedStatement stmt = connection.prepareStatement("SELECT * FROM " + tableName);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                try {
                    Product_1 product = new Product_1(
                            rs.getInt("productId"),
                            rs.getString("productName"),
                            rs.getString("productSwedishName"),
                            rs.getDouble("productPrice"),
                            rs.getString("productDietRestriction"),
                            rs.getInt("productStock"),
                            rs.getString("productDescription"),
                            rs.getString("productSize"),
                            rs.getString("productSwedishDescription")
                    );
                    products.add(product);
                } catch (SQLException e) {
                    System.err.println("Error reading data for a row: " + e.getMessage());
                    // Continue with next row instead of aborting entire operation
                }
            }

            System.out.println("Loaded " + products.size() + " products from database");
            productTable.setItems(products);
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            throw e; // Rethrow to be handled by caller
        }
    }

    private void loadTableDataFromService(String tableName) {
        System.out.println("Loading mock data for: " + tableName);
        try {
            List<Map<String, Object>> data = productService.getTableData(tableName);
            ObservableList<Product_1> products = FXCollections.observableArrayList();

            for (Map<String, Object> row : data) {
                Product_1 product = new Product_1(
                        (int) row.get("productId"),
                        (String) row.get("productName"),
                        (String) row.get("productSwedishName"),
                        (double) row.get("productPrice"),
                        (String) row.get("productDietRestriction"),
                        (int) row.get("productStock"),
                        (String) row.get("productDescription"),
                        (String) row.get("productSize"),
                        (String) row.get("productSwedishDescription")
                );
                products.add(product);
            }

            System.out.println("Loaded " + products.size() + " products from service");
            productTable.setItems(products);
        } catch (SQLException e) {
            showErrorAlert("Data Error", "Failed to load mock data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupRowClickListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                labelId.setText(String.valueOf(newSel.getProductId()));
                labelName.setText(newSel.getProductName());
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
}