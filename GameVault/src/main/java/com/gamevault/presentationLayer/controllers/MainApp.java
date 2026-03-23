package com.gamevault.presentationLayer.controllers;

import com.gamevault.dataLayer.DatabaseHelper;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        DatabaseHelper.initialise();

        stage.setTitle("GameVault — Gaming Store");
        stage.setMinWidth(900);
        stage.setMinHeight(620);

        showLoginScreen();
        stage.show();
    }

    public static void showLoginScreen() {
        LoginScreen screen = new LoginScreen();
        Scene scene = new Scene(screen.getRoot(), 1000, 680);
        scene.getStylesheets().add(
            MainApp.class.getResource("/com/gamevault/styles/dark.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("GameVault — Login");
    }

    public static void showStoreScreen() {
        StoreScreen screen = new StoreScreen();
        Scene scene = new Scene(screen.getRoot(), 1200, 750);
        scene.getStylesheets().add(
            MainApp.class.getResource("/com/gamevault/styles/dark.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("GameVault — Store");
        primaryStage.setMaximized(true);
    }

    public static void showAdminScreen() {
        AdminScreen screen = new AdminScreen();
        Scene scene = new Scene(screen.getRoot(), 1200, 750);
        scene.getStylesheets().add(
            MainApp.class.getResource("/com/gamevault/styles/dark.css").toExternalForm());
        primaryStage.setScene(scene);
        primaryStage.setTitle("GameVault — Admin Panel");
        primaryStage.setMaximized(true);
    }

    public static Stage getStage() { return primaryStage; }

    public static void main(String[] args) { launch(args); }
}
