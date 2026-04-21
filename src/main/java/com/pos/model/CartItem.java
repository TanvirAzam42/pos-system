package com.pos.model;

import javafx.beans.property.*;

public class CartItem {
    private final Product product;
    private final IntegerProperty quantity = new SimpleIntegerProperty();

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity.set(quantity);
    }

    public Product getProduct() { return product; }

    public int getQuantity() { return quantity.get(); }
    public void setQuantity(int v) { quantity.set(v); }
    public IntegerProperty quantityProperty() { return quantity; }

    // Convenience getters for TableView columns
    public String getProductName()     { return product.getName(); }
    public double getUnitPrice()       { return product.getPrice(); }
    public double getSubtotal()        { return product.getPrice() * quantity.get(); }
    public String getFormattedPrice()  { return String.format("₹%.2f", getUnitPrice()); }
    public String getFormattedTotal()  { return String.format("₹%.2f", getSubtotal()); }
}
