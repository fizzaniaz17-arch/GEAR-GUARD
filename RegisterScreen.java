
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

/**
 * UC-01 — Register Customer Account screen.
 */
public class RegisterScreen {

    private CustomerService customerService;

    public RegisterScreen() {
        try { customerService = new CustomerService(); } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        Scene scene = new Scene(scroll, 1100, 720);
        scene.getStylesheets().add(
                "data:text/css," + java.net.URLEncoder.encode(GearGuardStyles.MAIN_CSS,
                        java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20"));
        UIHelper.fadeIn(scroll);
        return scene;
    }

    private VBox buildContent() {
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
        root.setPadding(new Insets(48));
        root.setSpacing(24);

        // Header
        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        Label title = UIHelper.pageTitle("Create Your Account");
        Label sub = UIHelper.pageSubtitle("Register to start renting professional gear");
        header.getChildren().addAll(title, sub);

        // Form card
        VBox formCard = new VBox(20);
        formCard.setMaxWidth(700);
        formCard.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 16;
            -fx-background-radius: 16;
            -fx-padding: 36;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 20, 0, 0, 6);
            """);

        // ── Personal Details ──────────────────────────────────────────────────
        Label personalSection = UIHelper.sectionTitle("Personal Details");

        TextField nameField = new TextField();
        nameField.setPromptText("Full legal name");
        nameField.setPrefWidth(Double.MAX_VALUE);

        TextField emailField = new TextField();
        emailField.setPromptText("your@email.com");

        TextField phoneField = new TextField();
        phoneField.setPromptText("+1 (555) 000-0000");

        HBox nameEmailRow = new HBox(16,
                UIHelper.labeledField("Full Name", nameField),
                UIHelper.labeledField("Email Address", emailField));
        HBox.setHgrow(nameField, Priority.ALWAYS);
        HBox.setHgrow(emailField, Priority.ALWAYS);
        nameField.setMaxWidth(Double.MAX_VALUE);
        emailField.setMaxWidth(Double.MAX_VALUE);

        // ── Security ──────────────────────────────────────────────────────────
        Label securitySection = UIHelper.sectionTitle("Security");

        PasswordField passField = new PasswordField();
        passField.setPromptText("Minimum 8 characters");

        PasswordField confirmPassField = new PasswordField();
        confirmPassField.setPromptText("Re-enter password");

        HBox passRow = new HBox(16,
                UIHelper.labeledField("Password", passField),
                UIHelper.labeledField("Confirm Password", confirmPassField));
        HBox.setHgrow(passField, Priority.ALWAYS);
        HBox.setHgrow(confirmPassField, Priority.ALWAYS);
        passField.setMaxWidth(Double.MAX_VALUE);
        confirmPassField.setMaxWidth(Double.MAX_VALUE);

        // ── Verification & Payment ────────────────────────────────────────────
        Label verifySection = UIHelper.sectionTitle("Verification & Payment");

        TextField govIdField = new TextField();
        govIdField.setPromptText("Passport / National ID / Driver's License");
        govIdField.setMaxWidth(Double.MAX_VALUE);

        ComboBox<String> paymentCombo = new ComboBox<>();
        paymentCombo.getItems().addAll("CREDIT_CARD", "DEBIT_CARD", "BANK_TRANSFER");
        paymentCombo.setPromptText("Select payment method");
        paymentCombo.setMaxWidth(Double.MAX_VALUE);

        HBox payRow = new HBox(16,
                UIHelper.labeledField("Government ID Number", govIdField),
                UIHelper.labeledField("Preferred Payment Method", paymentCombo));
        HBox.setHgrow(govIdField, Priority.ALWAYS);
        HBox.setHgrow(paymentCombo, Priority.ALWAYS);

        // ── Terms ─────────────────────────────────────────────────────────────
        CheckBox termsCheck = new CheckBox(
                "I agree to the GearGuard Terms of Service and Rental Agreement Policy");
        termsCheck.setWrapText(true);
        termsCheck.setMaxWidth(Double.MAX_VALUE);

        // ── Message ───────────────────────────────────────────────────────────
        Label messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);

        // ── Buttons ───────────────────────────────────────────────────────────
        Button registerBtn = UIHelper.primaryBtn("Create Account");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(46);

        Button backBtn = UIHelper.secondaryBtn("← Back to Sign In");
        backBtn.setOnAction(e -> NavigationManager.getInstance().showLogin());

        registerBtn.setOnAction(e -> {
            if (!termsCheck.isSelected()) {
                showMsg(messageLabel,
                        "Please accept the Terms of Service to continue.", false);
                return;
            }
            ServiceResult<?> result = customerService.registerCustomer(
                    nameField.getText(), emailField.getText(), phoneField.getText(),
                    passField.getText(), confirmPassField.getText(),
                    govIdField.getText(),
                    paymentCombo.getValue() != null ? paymentCombo.getValue() : "");

            if (result.isSuccess()) {
                showMsg(messageLabel, result.getMessage(), true);
                customerService.loginCustomer(emailField.getText(), passField.getText());
                javafx.animation.PauseTransition pause = new javafx.animation.PauseTransition(
                        javafx.util.Duration.millis(600));
                pause.setOnFinished(event -> NavigationManager.getInstance().showDashboard());
                pause.play();
            } else {
                showMsg(messageLabel, result.getMessage(), false);
            }
        });

        formCard.getChildren().addAll(
                personalSection,
                nameEmailRow,
                UIHelper.labeledField("Phone Number", phoneField),
                UIHelper.divider(),
                securitySection,
                passRow,
                UIHelper.divider(),
                verifySection,
                payRow,
                UIHelper.divider(),
                termsCheck,
                messageLabel,
                registerBtn,
                backBtn
        );

        root.getChildren().addAll(header, formCard);
        return root;
    }

    private void showMsg(Label lbl, String text, boolean ok) {
        lbl.setText(text);
        lbl.setStyle(ok
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; -fx-border-color: #2ECC7140; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 12;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; -fx-border-color: #E74C3C40; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 12;");
        lbl.setVisible(true);
    }
}