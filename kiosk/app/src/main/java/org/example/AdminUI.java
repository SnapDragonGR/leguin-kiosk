package org.example;


import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.*;

public class AdminUI extends Application {

    private final DatabaseDAO dao = new DatabaseDAO();
    private final TableView<Map<String, Object>> tableView = new TableView<>();
    private final ComboBox<String> tableSelector = new ComboBox<>();
    private String selectedTable;
    private String primaryKey = "id"; // change this if your table uses another PK

    @Override
    public void start(Stage stage) {
        stage.setTitle("Admin Product Editor");

        tableSelector.getItems().addAll(
                "burger", "drinks", "fries", "meal", "nuggets", "sauce", "vegetable"
        );
        tableSelector.setPromptText("Select a table");
        tableSelector.setOnAction(e -> loadTable(tableSelector.getValue()));

        Button saveBtn = new Button("Save Changes");
        saveBtn.setOnAction(e -> saveSelectedRow());

        VBox root = new VBox(10, tableSelector, tableView, saveBtn);
        root.setPadding(new Insets(10));

        Scene scene = new Scene(root, 800, 500);
        stage.setScene(scene);
        stage.show();
    }

    private void loadTable(String tableName) {
        selectedTable = tableName;
        tableView.getColumns().clear();
        tableView.getItems().clear();

        try {
            List<Map<String, Object>> data = dao.getTableData(tableName);
            if (data.isEmpty()) return;

            Map<String, Object> sampleRow = data.get(0);
            for (String column : sampleRow.keySet()) {
                TableColumn<Map<String, Object>, String> col = new TableColumn<>(column);
                col.setCellValueFactory(cell -> {
                    Object val = cell.getValue().get(column);
                    return new SimpleStringProperty(val != null ? val.toString() : "");
                });
                col.setCellFactory(TextFieldTableCell.forTableColumn());
                col.setOnEditCommit(e -> {
                    Map<String, Object> row = e.getRowValue();
                    row.put(column, e.getNewValue());
                });
                tableView.getColumns().add(col);
            }

            tableView.setItems(FXCollections.observableArrayList(data));
            tableView.setEditable(true);

        } catch (SQLException e) {
            showAlert("Error loading table: " + e.getMessage());
        }
    }

    private void saveSelectedRow() {
        Map<String, Object> selectedRow = tableView.getSelectionModel().getSelectedItem();
        if (selectedRow == null) {
            showAlert("No row selected.");
            return;
        }

        try {
            Object pkVal = selectedRow.get(primaryKey);
            dao.editProduct(selectedTable, primaryKey, pkVal, selectedRow);
            showAlert("Row updated successfully!");
        } catch (SQLException e) {
            showAlert("Error saving row: " + e.getMessage());
        }
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
