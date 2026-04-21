package com.pos.controller;

import com.pos.dao.SaleDAO;
import javafx.fxml.FXML;
import javafx.scene.chart.*;

import java.util.Map;

public class ReportsController {

    @FXML private BarChart<String, Number>  dailyChart;
    @FXML private PieChart                  categoryChart;
    @FXML private CategoryAxis              dailyXAxis;
    @FXML private NumberAxis                dailyYAxis;

    private final SaleDAO saleDAO = new SaleDAO();

    @FXML
    public void initialize() {
        loadDailyChart();
        loadCategoryChart();
    }

    @FXML
    private void handleRefresh() {
        dailyChart.getData().clear();
        categoryChart.getData().clear();
        loadDailyChart();
        loadCategoryChart();
    }

    private void loadDailyChart() {
        Map<String, Double> data = saleDAO.getDailySalesLast7Days();

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Revenue (₹)");

        if (data.isEmpty()) {
            // Show placeholder data
            series.getData().add(new XYChart.Data<>("No data", 0));
        } else {
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }

        dailyChart.getData().add(series);
        dailyChart.setLegendVisible(false);
    }

    private void loadCategoryChart() {
        Map<String, Double> data = saleDAO.getRevenueByCategory();

        if (data.isEmpty()) {
            categoryChart.getData().add(new PieChart.Data("No sales yet", 1));
        } else {
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                categoryChart.getData().add(
                    new PieChart.Data(
                        entry.getKey() + " (₹" + String.format("%.0f", entry.getValue()) + ")",
                        entry.getValue()
                    )
                );
            }
        }
    }
}
