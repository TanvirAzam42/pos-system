package com.pos.controller;

import com.pos.dao.SaleDAO;
import com.pos.model.Sale;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class SalesController {

    @FXML private TableView<Sale>             salesTable;
    @FXML private TableColumn<Sale, Integer>  colId;
    @FXML private TableColumn<Sale, String>   colDate;
    @FXML private TableColumn<Sale, String>   colPayment;
    @FXML private TableColumn<Sale, Integer>  colItems;
    @FXML private TableColumn<Sale, String>   colTotal;

    @FXML private Label totalRevenueLabel;
    @FXML private Label totalSalesLabel;
    @FXML private Label avgSaleLabel;

    @FXML private DatePicker fromDate;
    @FXML private DatePicker toDate;

    private final SaleDAO saleDAO = new SaleDAO();

    @FXML
    public void initialize() {
        setupTable();
        loadAll();
        updateSummary();
    }

    private void setupTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colPayment.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));
        colItems.setCellValueFactory(new PropertyValueFactory<>("itemCount"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("formattedTotal"));
    }

    @FXML
    private void handleLoadAll() {
        loadAll();
    }

    @FXML
    private void handleFilter() {
        if (fromDate.getValue() == null || toDate.getValue() == null) {
            loadAll();
            return;
        }
        String from = fromDate.getValue() + " 00:00:00";
        String to   = toDate.getValue()   + " 23:59:59";
        salesTable.getItems().setAll(saleDAO.getByDateRange(from, to));
        updateSummary();
    }

    private void loadAll() {
        salesTable.getItems().setAll(saleDAO.getAll());
        updateSummary();
    }

    private void updateSummary() {
        double revenue  = saleDAO.getTotalRevenue();
        int    count    = saleDAO.getTotalSalesCount();
        double avg      = count > 0 ? revenue / count : 0;

        totalRevenueLabel.setText(String.format("₹%.2f", revenue));
        totalSalesLabel.setText(String.valueOf(count));
        avgSaleLabel.setText(String.format("₹%.2f", avg));
    }
}
