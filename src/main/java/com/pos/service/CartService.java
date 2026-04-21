package com.pos.service;

import com.pos.model.CartItem;
import com.pos.model.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class CartService {

    public static final double TAX_RATE = 0.18; // 18% GST

    private final ObservableList<CartItem> cart = FXCollections.observableArrayList();

    public void addItem(Product product, int quantity) {
        // If product already in cart, increase quantity
        for (CartItem item : cart) {
            if (item.getProduct().getId() == product.getId()) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        cart.add(new CartItem(product, quantity));
    }

    public void removeItem(CartItem item) {
        cart.remove(item);
    }

    public void increaseQuantity(CartItem item) {
        if (item.getQuantity() < item.getProduct().getStock()) {
            item.setQuantity(item.getQuantity() + 1);
        }
    }

    public void decreaseQuantity(CartItem item) {
        if (item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
        } else {
            removeItem(item);
        }
    }

    public double getSubtotal() {
        return cart.stream().mapToDouble(CartItem::getSubtotal).sum();
    }

    public double getTax() {
        return getSubtotal() * TAX_RATE;
    }

    public double getGrandTotal() {
        return getSubtotal() + getTax();
    }

    public ObservableList<CartItem> getCart() {
        return cart;
    }

    public boolean isEmpty() {
        return cart.isEmpty();
    }

    public void clear() {
        cart.clear();
    }
}
