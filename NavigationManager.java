package com.gearguard.ui;

import com.gearguard.ui.screens.*;
import com.gearguard.ui.screens.ReturnInspectionScreen;
import com.gearguard.ui.screens.DamageDisputeScreen;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Singleton navigation manager — handles all screen transitions.
 * Pattern: Singleton (GoF) + Navigator (GRASP Controller variant)
 */
public class NavigationManager {

    private static NavigationManager instance;
    private Stage stage;

    private NavigationManager() {}

    public static synchronized NavigationManager getInstance() {
        if (instance == null) instance = new NavigationManager();
        return instance;
    }

    public void init(Stage stage) { this.stage = stage; }

    public void showLogin() {
        setScene(new LoginScreen().build());
    }

    public void showRegister() {
        setScene(new RegisterScreen().build());
    }

    public void showDashboard() {
        setScene(new DashboardScreen().build());
    }

    public void showReserveEquipment() {
        setScene(new ReserveEquipmentScreen().build());
    }

    public void showMyReservations() {
        setScene(new MyReservationsScreen().build());
    }

    public void showPreRentalInspection(String agreementId) {
        setScene(new PreRentalInspectionScreen(agreementId).build());
    }

    public void showReturnInspection() {
        setScene(new ReturnInspectionScreen().build());
    }

    public void showDamageDispute(String penaltyId) {
        setScene(new DamageDisputeScreen(penaltyId).build());
    }

    public void showDisputeList() {
        setScene(new DamageDisputeScreen(null).build());
    }

    private void setScene(Scene scene) {
        stage.setScene(scene);
        stage.show();
        stage.toFront();
    }

    public Stage getStage() { return stage; }
}