package org.example.Product;

import java.net.URL;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.example.DBConnection_1;

public class DynamicAddProductController implements Initializable {
    @FXML private ChoiceBox<String> tableChoiceBox;
    @FXML private VBox formContainer;
    @FXML private Button submitButton;

    private final DatabaseDAO_1 dao = new DatabaseDAO_1();
    private final Map<String, Control> formFields = new HashMap<>();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Load the available tables from your database
        try (Connection conn = DBConnection_1.getConnection()) {
            List<String> tableNames = getTableNames(conn);
            tableChoiceBox.setItems(FXCollections.observableArrayList(tableNames));

            // Add listener to build the form when a table is selected
            tableChoiceBox.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldVal, newVal) -> {
                        if (newVal != null) {
                            buildFormForTable(newVal);
                        }
                    }
            );
        } catch (SQLException e) {
            showAlert("Database Error", "Failed to connect to database: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    // Get all table names - you may need to adapt this to your database
    private List<String> getTableNames(Connection conn) throws SQLException {
        // Here you can use your existing categories list as a starting point
        return Arrays.asList(
                "bread", "burger", "burger_meat", "burger_sauce", "burger_vegetable",
                "drinks", "fries", "meal", "meal_burger", "meal_drinks", "meal_fries",
                "meal_nugget", "meal_sauce", "meat", "nuggets", "sauce", "vegetable"
        );

        // Or implement table retrieval from database metadata
        // This can be moved to your DAO class later
    }

    private void buildFormForTable(String tableName) {
        // Clear the form
        formContainer.getChildren().clear();
        formFields.clear();

        try (Connection conn = DBConnection_1.getConnection()) {
            // Get columns for the selected table
            List<String> columns = dao.getTableColumns(conn, tableName);

            // Create form fields for each column
            for (String column : columns) {
                // Skip primary key columns
                if (column.equals(tableName + "_id")) {
                    continue;
                }

                createFieldForColumn(tableName, column);
            }
        } catch (SQLException e) {
            showAlert("Error", "Failed to build form: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void createFieldForColumn(String tableName, String column) {
        HBox row = new HBox(10);
        Label label = new Label(formatColumnNameForDisplay(column) + ":");
        Control field;

        // Choose appropriate control based on column name patterns
        if (column.endsWith("_id") && !column.startsWith(tableName)) {
            // Foreign key - create dropdown
            ChoiceBox<String> choiceBox = new ChoiceBox<>();
            // TODO: Populate with values from referenced table
            field = choiceBox;
        }
        else if (column.contains("price") || column.contains("cost")) {
            // Numeric field with decimal validation
            TextField textField = new TextField();
            textField.setPromptText("Enter price");

            // Add numeric validation
            textField.textProperty().addListener((obs, old, newVal) -> {
                if (!newVal.matches("\\d*\\.?\\d*")) {
                    textField.setText(old);
                }
            });
            field = textField;
        }
        else if (column.contains("stock") || column.equals("quantity")) {
            // Integer field
            TextField textField = new TextField();
            textField.setPromptText("Enter quantity");

            // Add integer validation
            textField.textProperty().addListener((obs, old, newVal) -> {
                if (!newVal.matches("\\d*")) {
                    textField.setText(old);
                }
            });
            field = textField;
        }
        else if (column.contains("diet")) {
            // Diet field with predefined options
            TextField textField = new TextField();
            textField.setPromptText("e.g., Vegetarian, Vegan, Gluten-Free");

            // Add button to show options
            Button optionsButton = new Button("Options");
            optionsButton.setOnAction(this::handleDietOptions);

            row.getChildren().addAll(label, textField, optionsButton);
            formFields.put(column, textField);
            formContainer.getChildren().add(row);
            return; // Skip the standard row addition
        }
        else if (column.contains("size")) {
            // Size field with predefined options
            TextField textField = new TextField();
            textField.setPromptText("e.g., Small, Medium, Large");

            // Add button to show options
            Button optionsButton = new Button("Options");
            optionsButton.setOnAction(this::handleSizeOptions);

            row.getChildren().addAll(label, textField, optionsButton);
            formFields.put(column, textField);
            formContainer.getChildren().add(row);
            return; // Skip the standard row addition
        }
        else if (column.startsWith("is_") || column.startsWith("has_") || column.contains("kids_size")) {
            // Boolean field
            CheckBox checkBox = new CheckBox();
            field = checkBox;
        }
        else {
            // Default text field
            TextField textField = new TextField();
            field = textField;
        }

        row.getChildren().addAll(label, field);
        formContainer.getChildren().add(row);
        formFields.put(column, field);
    }

    // Format column name for better display (e.g., "burger_name" -> "Burger Name")
    private String formatColumnNameForDisplay(String columnName) {
        String[] parts = columnName.split("_");
        StringBuilder formatted = new StringBuilder();

        for (String part : parts) {
            if (!part.isEmpty()) {
                formatted.append(Character.toUpperCase(part.charAt(0)))
                        .append(part.substring(1))
                        .append(" ");
            }
        }

        return formatted.toString().trim();
    }

    @FXML
    private void handleSubmit(ActionEvent event) {
        String tableName = tableChoiceBox.getValue();
        if (tableName == null) {
            showAlert("Error", "Please select a table first.", Alert.AlertType.ERROR);
            return;
        }

        Map<String, Object> values = new HashMap<>();

        // Collect values from the form fields
        for (Map.Entry<String, Control> entry : formFields.entrySet()) {
            String column = entry.getKey();
            Control control = entry.getValue();
            Object value = null;

            if (control instanceof TextField) {
                String text = ((TextField) control).getText().trim();

                // Handle numeric conversion
                if (column.contains("price") || column.contains("cost")) {
                    try {
                        value = text.isEmpty() ? null : Double.parseDouble(text);
                    } catch (NumberFormatException e) {
                        showAlert("Input Error", "Please enter a valid number for " + column, Alert.AlertType.ERROR);
                        return;
                    }
                }
                else if (column.contains("stock") || column.equals("quantity")) {
                    try {
                        value = text.isEmpty() ? null : Integer.parseInt(text);
                    } catch (NumberFormatException e) {
                        showAlert("Input Error", "Please enter a valid integer for " + column, Alert.AlertType.ERROR);
                        return;
                    }
                }
                else {
                    value = text.isEmpty() ? null : text;
                }
            }
            else if (control instanceof CheckBox) {
                value = ((CheckBox) control).isSelected();
            }
            else if (control instanceof ChoiceBox) {
                value = ((ChoiceBox<?>) control).getValue();
            }

            if (value != null) {
                values.put(column, value);
            }
        }

        // Create a Product_1 object to use with your existing dao.addProduct method
        Product_1 product = createProductFromValues(values);

        try {
            // Use your existing method to add the product
            int generatedId = dao.addProduct(tableName, product);

            if (generatedId > 0) {
                showAlert("Success", "Product added successfully with ID: " + generatedId, Alert.AlertType.INFORMATION);
                clearForm();
            } else {
                showAlert("Error", "Failed to add product.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            showAlert("Error", "Failed to add product: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private Product_1 createProductFromValues(Map<String, Object> values) {
        // Create a new Product_1 with default values
        Product_1 product = new Product_1();

        // Populate product fields based on values map
        // You'll need to adapt this based on your actual Product_1 class structure
        for (Map.Entry<String, Object> entry : values.entrySet()) {
            String column = entry.getKey();
            Object value = entry.getValue();

            // Match column names to product fields
            if (column.endsWith("_name")) {
                product.setProductName(value.toString());
            }
            else if (column.endsWith("_name_swedish")) {
                product.setProductSwedishName(value.toString());
            }
            else if (column.endsWith("_price")) {
                product.setProductPrice((Double) value);
            }
            else if (column.endsWith("_diet_restriction")) {
                product.setProductDietRestriction(value.toString());
            }
            else if (column.endsWith("_stock")) {
                product.setProductStock((Integer) value);
            }
            else if (column.endsWith("_description")) {
                product.setProductDescription(value.toString());
            }
            else if (column.endsWith("_description_swedish")) {
                product.setProductSwedishDescription(value.toString());
            }
            else if (column.endsWith("_size")) {
                product.setProductSize(value.toString());
            }
            else if (column.contains("kids_size")) {
                product.setKidsSize((Boolean) value);
            }
            // Add more mappings as needed
        }

        return product;
    }

    @FXML
    private void clearForm() {
        for (Control control : formFields.values()) {
            if (control instanceof TextField) {
                ((TextField) control).clear();
            } else if (control instanceof CheckBox) {
                ((CheckBox) control).setSelected(false);
            } else if (control instanceof ChoiceBox) {
                ((ChoiceBox<?>) control).setValue(null);
            }
        }
    }

    @FXML
    private void handleDietOptions(ActionEvent event) {
        // Reuse your existing diet options dialog logic
        // You may need to adapt this to work with the dynamic form
        String[] dietOptions = {"None", "Vegetarian", "Vegan", "Gluten-Free", "Lactose-Free"};
        showOptionsDialog(event, "Diet Restriction Options", dietOptions, "diet");
    }

    @FXML
    private void handleSizeOptions(ActionEvent event) {
        // Reuse your existing size options dialog logic
        String[] sizeOptions = {"Small", "Medium", "Large", "XL", "Standard"};
        showOptionsDialog(event, "Size Options", sizeOptions, "size");
    }

    private void showOptionsDialog(ActionEvent event, String title, String[] options, String fieldType) {
        // Find the appropriate field to update
        TextField targetField = null;
        for (Map.Entry<String, Control> entry : formFields.entrySet()) {
            if (entry.getKey().contains(fieldType) && entry.getValue() instanceof TextField) {
                targetField = (TextField) entry.getValue();
                break;
            }
        }

        if (targetField == null) return;

        // Create and display the dialog
        // This part is similar to your existing code for diet/size options
        TextField finalTargetField = targetField;
        // Implement similar to your existing diet/size options methods
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
