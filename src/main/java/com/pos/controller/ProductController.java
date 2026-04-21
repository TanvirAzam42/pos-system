package com.pos.controller;

import com.pos.dao.ProductDAO;
import com.pos.model.Product;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ProductController {

    @FXML private TableView<Product>            productTable;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String>  colName;
    @FXML private TableColumn<Product, String>  colCategory;
    @FXML private TableColumn<Product, Double>  colPrice;
    @FXML private TableColumn<Product, Integer> colStock;

    @FXML private TextField  nameField;
    @FXML private TextField  categoryField;
    @FXML private TextField  priceField;
    @FXML private TextField  stockField;
    @FXML private TextField  searchField;
    @FXML private Label      statusLabel;
    @FXML private Button     updateBtn;
    @FXML private Button     deleteBtn;

    private final ProductDAO productDAO  = new ProductDAO();
    private Product selectedProduct = null;

    @FXML
    public void initialize() {
        setupTable();
        refreshTable();

        // Populate form on row selection
        productTable.getSelectionModel().selectedItemProperty().addListener((obs, old, p) -> {
            selectedProduct = p;
            if (p != null) {
                nameField.setText(p.getName());
                categoryField.setText(p.getCategory());
                priceField.setText(String.valueOf(p.getPrice()));
                stockField.setText(String.valueOf(p.getStock()));
                updateBtn.setDisable(false);
                deleteBtn.setDisable(false);
            }
        });

        // Live search
        searchField.textProperty().addListener((obs, o, n) -> {
            if (n.isBlank()) refreshTable();
            else productTable.getItems().setAll(productDAO.search(n.trim()));
        });

        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("₹%.2f", v));
            }
        });
    }

    @FXML
    private void handleAdd() {
        if (!validateForm()) return;
        Product p = new Product(0, nameField.getText().trim(),
            categoryField.getText().trim(),
            Double.parseDouble(priceField.getText().trim()),
            Integer.parseInt(stockField.getText().trim()));
        productDAO.save(p);
        clearForm();
        refreshTable();
        setStatus("Product added successfully.", true);
    }

    @FXML
    private void handleUpdate() {
        if (selectedProduct == null || !validateForm()) return;
        selectedProduct.setName(nameField.getText().trim());
        selectedProduct.setCategory(categoryField.getText().trim());
        selectedProduct.setPrice(Double.parseDouble(priceField.getText().trim()));
        selectedProduct.setStock(Integer.parseInt(stockField.getText().trim()));
        productDAO.update(selectedProduct);
        clearForm();
        refreshTable();
        setStatus("Product updated.", true);
    }

    @FXML
    private void handleDelete() {
        if (selectedProduct == null) return;
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete '" + selectedProduct.getName() + "'?", ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().filter(b -> b == ButtonType.YES).ifPresent(b -> {
            productDAO.delete(selectedProduct.getId());
            clearForm();
            refreshTable();
            setStatus("Product deleted.", true);
        });
    }

    @FXML
    private void handleClear() {
        clearForm();
    }

    private boolean validateForm() {
        try {
            String name = nameField.getText().trim();
            if (name.isEmpty()) throw new Exception("Name required");
            double price = Double.parseDouble(priceField.getText().trim());
            if (price < 0) throw new Exception("Price must be positive");
            int stock = Integer.parseInt(stockField.getText().trim());
            if (stock < 0) throw new Exception("Stock cannot be negative");
            return true;
        } catch (NumberFormatException e) {
            setStatus("Price and Stock must be numbers.", false);
            return false;
        } catch (Exception e) {
            setStatus(e.getMessage(), false);
            return false;
        }
    }

    private void refreshTable() {
        productTable.getItems().setAll(productDAO.getAll());
    }

    private void clearForm() {
        nameField.clear(); categoryField.clear();
        priceField.clear(); stockField.clear();
        selectedProduct = null;
        productTable.getSelectionModel().clearSelection();
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    }

    private void setStatus(String msg, boolean ok) {
        statusLabel.setText(msg);
        statusLabel.setStyle(ok ? "-fx-text-fill: #27ae60;" : "-fx-text-fill: #e74c3c;");
    }
}
