package com.gearguard.ui.screens;

import com.gearguard.service.CustomerService;
import com.gearguard.service.ServiceResult;
import com.gearguard.ui.GearGuardStyles;
import com.gearguard.ui.NavigationManager;
import com.gearguard.ui.UIHelper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;

/**
 * UC-01 support: Login screen for Customer and Staff.
 */
public class LoginScreen {

    private CustomerService customerService;
    private Label messageLabel;

    private String initError = null;

    public LoginScreen() {
        try {
            customerService = new CustomerService();
        } catch (Exception e) {
            e.printStackTrace();
            initError = e.getMessage();
        }
    }

    public Scene build() {
        // ── Root layout ───────────────────────────────────────────────────────
        HBox root = new HBox();
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // ── LEFT: branding panel ──────────────────────────────────────────────
        VBox leftPanel = buildLeftPanel();
        leftPanel.setPrefWidth(520);
        leftPanel.setMinWidth(380);

        // ── RIGHT: form panel ─────────────────────────────────────────────────
        VBox rightPanel = buildRightPanel();
        HBox.setHgrow(rightPanel, Priority.ALWAYS);

        root.getChildren().addAll(leftPanel, rightPanel);

        Scene scene = new Scene(root, 1100, 720);
        scene.getStylesheets().add(
                "data:text/css," + java.net.URLEncoder.encode(GearGuardStyles.MAIN_CSS,
                        java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20"));
        UIHelper.fadeIn(root);
        return scene;
    }

    // ── Left branding panel ───────────────────────────────────────────────────
    private VBox buildLeftPanel() {
        VBox panel = new VBox();
        panel.setStyle("""
            -fx-background-color: #0A0C10;
            -fx-border-color: #1E2330;
            -fx-border-width: 0 1 0 0;
            """);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(60, 48, 60, 48));
        panel.setSpacing(0);

        // Decorative circles
        StackPane decorStack = new StackPane();
        Circle c1 = new Circle(130, Color.web("#F5A623", 0.04));
        Circle c2 = new Circle(90,  Color.web("#F5A623", 0.06));
        Circle c3 = new Circle(50,  Color.web("#F5A623", 0.10));
        decorStack.getChildren().addAll(c1, c2, c3);
        decorStack.setPrefHeight(260);

        // Logo mark inside circles
        Label logoMark = new Label("⬡");
        logoMark.setStyle("-fx-font-size: 48px; -fx-text-fill: #F5A623;");
        decorStack.getChildren().add(logoMark);

        // Brand name
        Label brandName = new Label("GearGuard");
        brandName.setStyle("-fx-font-size: 38px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");

        Label tagline = new Label("Professional Equipment\nRental Management");
        tagline.setStyle("-fx-font-size: 15px; -fx-text-fill: #8891A8; -fx-text-alignment: center;");
        tagline.setTextAlignment(TextAlignment.CENTER);

        // Feature chips
        VBox features = new VBox(10);
        features.setAlignment(Pos.CENTER);
        features.setPadding(new Insets(32, 0, 0, 0));
        features.getChildren().addAll(
                featureChip("📷", "Camera & Drone Inventory"),
                featureChip("🔍", "Digital Inspection System"),
                featureChip("⚡", "Health Score Monitoring"),
                featureChip("🛡", "Damage Dispute Resolution")
        );

        panel.getChildren().addAll(decorStack, brandName, tagline, features);
        return panel;
    }

    private HBox featureChip(String icon, String text) {
        Label ic = new Label(icon);
        ic.setStyle("-fx-font-size: 14px;");
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 13px;");
        HBox chip = new HBox(10, ic, lbl);
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 20; -fx-background-radius: 20;
            -fx-padding: 8 16;
            """);
        chip.setMaxWidth(260);
        return chip;
    }

    // ── Right form panel ──────────────────────────────────────────────────────
    private VBox buildRightPanel() {
        VBox panel = new VBox();
        panel.setAlignment(Pos.CENTER);
        panel.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // Form card
        VBox formCard = new VBox(20);
        formCard.setMaxWidth(420);
        formCard.setMinWidth(360);
        formCard.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 16;
            -fx-background-radius: 16;
            -fx-padding: 40;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 24, 0, 0, 8);
            """);

        // Header
        Label heading = new Label("Welcome back");
        heading.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label subheading = new Label("Sign in to your GearGuard account");
        subheading.setStyle("-fx-font-size: 13px; -fx-text-fill: #8891A8;");

        // Role toggle
        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton customerRole = new RadioButton("Customer");
        customerRole.setToggleGroup(roleGroup);
        customerRole.setSelected(true);
        RadioButton staffRole = new RadioButton("Staff / Owner");
        staffRole.setToggleGroup(roleGroup);
        HBox roleRow = new HBox(16, customerRole, staffRole);
        roleRow.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 8; -fx-background-radius: 8;
            -fx-padding: 10 16;
            """);

        // Email
        TextField emailField = new TextField();
        emailField.setPromptText("your@email.com");
        emailField.setPrefWidth(Double.MAX_VALUE);

        // Password
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("••••••••");
        passwordField.setPrefWidth(Double.MAX_VALUE);

        // Message label
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);

        // Sign In button
        Button signInBtn = UIHelper.primaryBtn("Sign In");
        signInBtn.setMaxWidth(Double.MAX_VALUE);
        signInBtn.setPrefHeight(46);
        signInBtn.setStyle(signInBtn.getStyle() +
                "-fx-font-size: 14px;");

        // Register link
        Hyperlink registerLink = new Hyperlink("Don't have an account? Register here");
        registerLink.setStyle("-fx-text-fill: #F5A623; -fx-border-color: transparent; -fx-underline: false;");
        registerLink.setOnAction(e -> NavigationManager.getInstance().showRegister());

        // Demo credentials hint
        Label hint = new Label("Demo: admin@gearguard.com / admin123");
        hint.setStyle("-fx-text-fill: #444D60; -fx-font-size: 11px;");

        // Wire actions
        signInBtn.setOnAction(e -> handleLogin(
                emailField.getText(), passwordField.getText(),
                customerRole.isSelected()));

        passwordField.setOnAction(e -> signInBtn.fire());

        formCard.getChildren().addAll(
                heading, subheading,
                UIHelper.divider(),
                UIHelper.labeledField("Sign in as", roleRow),
                UIHelper.labeledField("Email Address", emailField),
                UIHelper.labeledField("Password", passwordField),
                messageLabel,
                signInBtn,
                registerLink,
                hint
        );

        panel.getChildren().add(formCard);
        return panel;
    }

    private void handleLogin(String email, String password, boolean isCustomer) {
        if (customerService == null) {
            showMessage("Startup error: " + (initError != null ? initError : "unknown — check console"), false);
            return;
        }

        ServiceResult<?> result = isCustomer
                ? customerService.loginCustomer(email, password)
                : customerService.loginStaff(email, password);

        if (result.isSuccess()) {
            NavigationManager.getInstance().showDashboard();
        } else {
            showMessage(result.getMessage(), false);
        }
    }

    private void showMessage(String text, boolean success) {
        messageLabel.setText(text);
        messageLabel.setStyle(success
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; " +
                "-fx-border-color: #2ECC7140; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 12;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; " +
                "-fx-border-color: #E74C3C40; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 12;");
        messageLabel.setVisible(true);
    }
}