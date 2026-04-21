package com.pos.controller;

import com.pos.util.InvoiceGenerator;

import com.pos.dao.ProductDAO;
import com.pos.dao.SaleDAO;
import com.pos.model.CartItem;
import com.pos.model.Product;
import com.pos.service.CartService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class BillingController {

    // ── Product panel ──
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilter;
    @FXML private TableView<Product> productTable;
    @FXML private TableColumn<Product, String>  colProdName;
    @FXML private TableColumn<Product, String>  colProdCategory;
    @FXML private TableColumn<Product, Double>  colProdPrice;
    @FXML private TableColumn<Product, Integer> colProdStock;

    // ── Cart panel ──
    @FXML private TableView<CartItem> cartTable;
    @FXML private TableColumn<CartItem, String>  colCartName;
    @FXML private TableColumn<CartItem, Integer> colCartQty;
    @FXML private TableColumn<CartItem, String>  colCartPrice;
    @FXML private TableColumn<CartItem, String>  colCartTotal;

    // ── Summary ──
    @FXML private Label subtotalLabel;
    @FXML private Label taxLabel;
    @FXML private Label grandTotalLabel;
    @FXML private ComboBox<String> paymentCombo;
    @FXML private Label statusLabel;

    private final CartService    cartService = new CartService();
    private final ProductDAO     productDAO  = new ProductDAO();
    private final SaleDAO        saleDAO     = new SaleDAO();

    @FXML
    public void initialize() {
        setupProductTable();
        setupCartTable();
        setupSearch();
        loadCategories();
        loadProducts(productDAO.getAll());
        paymentCombo.getItems().addAll("Cash", "Card", "UPI", "Net Banking");
        paymentCombo.getSelectionModel().selectFirst();
    }

    // ─────────────── Setup ───────────────

    private void setupProductTable() {
        colProdName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colProdCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colProdStock.setCellValueFactory(new PropertyValueFactory<>("stock"));

        colProdPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colProdPrice.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Double v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty || v == null ? null : String.format("₹%.2f", v));
            }
        });

        // Color low-stock rows red
        productTable.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Product p, boolean empty) {
                super.updateItem(p, empty);
                if (!empty && p != null && p.getStock() <= 5) {
                    setStyle("-fx-background-color: #fff3f3;");
                } else {
                    setStyle("");
                }
            }
        });

        // Double-click to add to cart
        productTable.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) handleAddToCart();
        });
    }

    private void setupCartTable() {
        colCartName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCartQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colCartPrice.setCellValueFactory(new PropertyValueFactory<>("formattedPrice"));
        colCartTotal.setCellValueFactory(new PropertyValueFactory<>("formattedTotal"));
        cartTable.setItems(cartService.getCart());
    }

    private void setupSearch() {
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal.isBlank()) loadProducts(productDAO.getAll());
            else loadProducts(productDAO.search(newVal.trim()));
        });
    }

    private void loadCategories() {
        List<String> cats = productDAO.getAllCategories();
        categoryFilter.setItems(FXCollections.observableArrayList(cats));
        categoryFilter.getSelectionModel().selectFirst();
        categoryFilter.setOnAction(e -> {
            String selected = categoryFilter.getValue();
            if ("All".equals(selected)) loadProducts(productDAO.getAll());
            else loadProducts(productDAO.getByCategory(selected));
        });
    }

    private void loadProducts(List<Product> products) {
        productTable.getItems().setAll(products);
    }

    // ─────────────── Actions ───────────────

    @FXML
    private void handleAddToCart() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select a product first.", false);
            return;
        }
        if (selected.getStock() <= 0) {
            setStatus("'" + selected.getName() + "' is out of stock.", false);
            return;
        }
        cartService.addItem(selected, 1);
        refreshTotals();
        setStatus("Added: " + selected.getName(), true);
    }

    @FXML
    private void handleRemoveFromCart() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        cartService.removeItem(selected);
        refreshTotals();
        setStatus("Removed: " + selected.getProductName(), true);
    }

    @FXML
    private void handleIncreaseQty() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        if (selected.getQuantity() >= selected.getProduct().getStock()) {
            setStatus("Cannot exceed available stock.", false);
            return;
        }
        cartService.increaseQuantity(selected);
        cartTable.refresh();
        refreshTotals();
    }

    @FXML
    private void handleDecreaseQty() {
        CartItem selected = cartTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        cartService.decreaseQuantity(selected);
        cartTable.refresh();
        refreshTotals();
    }

    @FXML
    private void handleClearCart() {
        cartService.clear();
        refreshTotals();
        setStatus("Cart cleared.", true);
    }

    @FXML
    private void handleCheckout() {
        if (cartService.isEmpty()) {
            setStatus("Cart is empty!", false);
            return;
        }
        String method = paymentCombo.getValue();
        if (method == null) {
            setStatus("Select a payment method.", false);
            return;
        }

        // Confirm dialog
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Checkout");
        confirm.setHeaderText("Complete sale of " + String.format("₹%.2f", cartService.getGrandTotal()) + "?");
        confirm.setContentText("Payment: " + method);
        if (confirm.showAndWait().filter(b -> b == ButtonType.OK).isEmpty()) return;

        // Save to DB
        int saleId = saleDAO.saveSale(cartService.getCart(), cartService.getGrandTotal(), method);

        // Deduct stock
        for (CartItem item : cartService.getCart()) {
            productDAO.updateStock(
                item.getProduct().getId(),
                item.getProduct().getStock() - item.getQuantity()
            );
        }

        // Generate PDF invoice
        InvoiceGenerator.generate(cartService.getCart(), cartService.getGrandTotal(), saleId, method);

        // Reset
        cartService.clear();
        refreshTotals();
        loadProducts(productDAO.getAll()); // refresh stock display
        setStatus("Sale #" + saleId + " complete! Invoice generated.", true);
    }

    // ─────────────── Helpers ───────────────

    private void refreshTotals() {
        subtotalLabel.setText(String.format("₹%.2f", cartService.getSubtotal()));
        taxLabel.setText(String.format("₹%.2f", cartService.getTax()));
        grandTotalLabel.setText(String.format("₹%.2f", cartService.getGrandTotal()));
        cartTable.refresh();
    }

    private void setStatus(String msg, boolean ok) {
        statusLabel.setText(msg);
        statusLabel.setStyle(ok ? "-fx-text-fill: #27ae60;" : "-fx-text-fill: #e74c3c;");
    }
}
