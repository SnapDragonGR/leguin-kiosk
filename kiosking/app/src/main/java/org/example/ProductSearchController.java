package org.example;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ProductSearchController implements Initializable {

  @FXML private TextField searchField;
  @FXML private TableView<ProductItem> productTable;
  @FXML private TableColumn<ProductItem, Integer> idColumn;
  @FXML private TableColumn<ProductItem, String> nameColumn;
  @FXML private TableColumn<ProductItem, String> descriptionColumn;
  @FXML private TableColumn<ProductItem, Double> priceColumn;
  @FXML private Button editButton;

  private DatabaseDAO databaseDAO;
  private ObservableList<ProductItem> allProducts;
  private ObservableList<ProductItem> filteredProducts;

  // Product data model for table display
  public static class ProductItem {
    private final SimpleIntegerProperty id;
    private final SimpleStringProperty name;
    private final SimpleStringProperty description;
    private final SimpleDoubleProperty price;

    public ProductItem(int id, String name, String description, double price) {
      this.id = new SimpleIntegerProperty(id);
      this.name = new SimpleStringProperty(name);
      this.description = new SimpleStringProperty(description);
      this.price = new SimpleDoubleProperty(price);
    }

    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getDescription() { return description.get(); }
    public double getPrice() { return price.get(); }
  }

  @Override
  public void initialize(URL url, ResourceBundle rb) {
    databaseDAO = new DatabaseDAO();

    // Set up table columns
    idColumn.setCellValueFactory(cellData -> cellData.getValue().id.asObject());
    nameColumn.setCellValueFactory(cellData -> cellData.getValue().name);
    descriptionColumn.setCellValueFactory(cellData -> cellData.getValue().description);
    priceColumn.setCellValueFactory(cellData -> cellData.getValue().price.asObject());

    // Initialize products
    loadProducts();

    // Disable edit button until selection is made
    editButton.setDisable(true);

    // Add listener for table selection
    productTable.getSelectionModel().selectedItemProperty().addListener(
        (obs, oldSelection, newSelection) -> editButton.setDisable(newSelection == null)
    );
  }

  private void loadProducts() {
    try {
      List<Map<String, Object>> productsData = databaseDAO.getTableData("products");

      allProducts = FXCollections.observableArrayList(
          productsData.stream()
              .map(row -> new ProductItem(
                  (Integer) row.get("id"),
                  (String) row.get("name"),
                  (String) row.get("description"),
                  ((Number) row.get("price")).doubleValue()))
              .collect(Collectors.toList())
      );

      filteredProducts = FXCollections.observableArrayList(allProducts);
      productTable.setItems(filteredProducts);

    } catch (SQLException e) {
      showAlert("Database Error", "Could not load products", e.getMessage(), Alert.AlertType.ERROR);
    }
  }

  @FXML
  private void handleSearch() {
    String searchTerm = searchField.getText().trim().toLowerCase();

    if (searchTerm.isEmpty()) {
      filteredProducts.setAll(allProducts);
    } else {
      filteredProducts.setAll(
          allProducts.stream()
              .filter(product ->
                  String.valueOf(product.getId()).contains(searchTerm) ||
                      product.getName().toLowerCase().contains(searchTerm))
              .collect(Collectors.toList())
      );
    }

    productTable.setItems(filteredProducts);
  }

  @FXML
  private void handleEdit() {
    ProductItem selectedProduct = productTable.getSelectionModel().getSelectedItem();
    if (selectedProduct == null) {
      showAlert("Selection Error", "No Product Selected",
          "Please select a product to edit.", Alert.AlertType.WARNING);
      return;
    }

    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/product_edit.fxml"));
      Parent root = loader.load();

      // Get controller and initialize with selected product
      EditProductController controller = loader.getController();
      controller.initData(selectedProduct.getId(),
          selectedProduct.getName(),
          selectedProduct.getDescription(),
          selectedProduct.getPrice());

      Stage stage = new Stage();
      stage.setTitle("Edit Product");
      stage.setScene(new Scene(root));
      stage.setOnHidden(e -> refreshTable());

      // Close search window
      Stage currentStage = (Stage) editButton.getScene().getWindow();
      stage.initOwner(currentStage.getOwner());
      currentStage.close();

      stage.show();

    } catch (IOException e) {
      showAlert("FXML Error", "Could not open edit form",
          e.getMessage(), Alert.AlertType.ERROR);
    }
  }

  private void refreshTable() {
    loadProducts();
  }

  @FXML
  private void handleCancel(ActionEvent event) {
    Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
    stage.close();
  }

  private void showAlert(String title, String header, String content, Alert.AlertType type) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(header);
    alert.setContentText(content);
    alert.showAndWait();
  }
}