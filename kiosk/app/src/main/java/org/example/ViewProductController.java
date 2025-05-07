package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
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

    private final ProductService_1 productService = new ProductService_1();

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("productId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("productName"));

        setupProductChoiceBox();
        setupRowClickListener();

        try {
            loadTableData("burger");
        } catch (SQLException e) {
            e.printStackTrace();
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
            try {
                loadTableData(productChoice.getValue());
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });
    }

    private void loadTableData(String tableName) throws SQLException {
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

        productTable.setItems(products);
    }

    private void setupRowClickListener() {
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                labelId.setText(String.valueOf(newSel.getProductId()));
                labelName.setText(newSel.getProductName());
            }
        }
        );
    }
}