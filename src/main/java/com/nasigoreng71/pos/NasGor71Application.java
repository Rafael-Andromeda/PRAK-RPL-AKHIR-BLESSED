package com.nasigoreng71.pos;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * NasGor71Application
 * -------------------
 * Entry point utama aplikasi POS Nasi Goreng 71 (JavaFX).
 * Membuka tampilan Kasir.fxml saat aplikasi dijalankan.
 */
public class NasGor71Application extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Memuat file FXML Kasir.fxml dari resources
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/nasigoreng71/pos/Kasir.fxml")
        );

        Parent root = loader.load();

        Scene scene = new Scene(root);

        primaryStage.setTitle("POS - Nasi Goreng 71");
        primaryStage.setScene(scene);
        primaryStage.setResizable(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
