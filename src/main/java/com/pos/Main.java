package com.pos;

import com.pos.dao.DBConnection;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Initialize database tables on first run
        DBConnection.initialize();

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab billingTab  = new Tab("🛒  Billing",  loadFXML("/com/pos/billing.fxml"));
        Tab productsTab = new Tab("📦  Products", loadFXML("/com/pos/products.fxml"));
        Tab salesTab    = new Tab("📋  Sales",    loadFXML("/com/pos/sales.fxml"));
        Tab reportsTab  = new Tab("📊  Reports",  loadFXML("/com/pos/reports.fxml"));

        tabPane.getTabs().addAll(billingTab, productsTab, salesTab, reportsTab);

        Scene scene = new Scene(tabPane, 1100, 700);
        scene.getStylesheets().add(getClass().getResource("/com/pos/styles.css").toExternalForm());

        primaryStage.setTitle("POS System");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    private Parent loadFXML(String path) throws Exception {
        return FXMLLoader.load(getClass().getResource(path));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
