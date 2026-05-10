package com.gearguard.ui;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * GearGuard JavaFX Application entry point.
 * Architecture: Layered (UI → Service → DAO → DB)
 */
public class GearGuardApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        stage.setTitle("GearGuard — Professional Equipment Rental Management");
        stage.setMinWidth(1100);
        stage.setMinHeight(700);

        // Center on screen
        Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
        stage.setWidth(Math.min(1440, bounds.getWidth() * 0.9));
        stage.setHeight(Math.min(900, bounds.getHeight() * 0.9));
        stage.centerOnScreen();

        // Navigate to sign-in
        NavigationManager.getInstance().init(stage);
        NavigationManager.getInstance().showLogin();

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}