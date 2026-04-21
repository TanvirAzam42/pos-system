package com.pos.model;

import javafx.beans.property.*;

public class Sale {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final DoubleProperty total = new SimpleDoubleProperty();
    private final StringProperty paymentMethod = new SimpleStringProperty();
    private final StringProperty date = new SimpleStringProperty();
    private final IntegerProperty itemCount = new SimpleIntegerProperty();

    public Sale() {}

    public Sale(int id, double total, String paymentMethod, String date, int itemCount) {
        this.id.set(id);
        this.total.set(total);
        this.paymentMethod.set(paymentMethod);
        this.date.set(date);
        this.itemCount.set(itemCount);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public double getTotal() { return total.get(); }
    public DoubleProperty totalProperty() { return total; }
    public String getFormattedTotal() { return String.format("₹%.2f", total.get()); }

    public String getPaymentMethod() { return paymentMethod.get(); }
    public StringProperty paymentMethodProperty() { return paymentMethod; }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }

    public int getItemCount() { return itemCount.get(); }
    public IntegerProperty itemCountProperty() { return itemCount; }
}
