package com.gearguard.ui.screens;

import com.gearguard.model.*;
import com.gearguard.service.InspectionService;
import com.gearguard.service.ServiceResult;
import com.gearguard.ui.GearGuardStyles;
import com.gearguard.ui.NavigationManager;
import com.gearguard.ui.UIHelper;
import com.gearguard.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * UC-04 — Perform Pre-Rental Digital Inspection.
 * Customer reviews equipment condition and digitally signs off.
 */
public class PreRentalInspectionScreen extends BaseLayout {

    private final String agreementId;
    private InspectionService inspectionService;
    private InspectionRecord currentRecord;
    private VBox contentArea;
    private int currentStep = 0;
    private Label messageLabel;

    public PreRentalInspectionScreen(String agreementId) {
        activeNav = "reservations";
        this.agreementId = agreementId;
        try { inspectionService = new InspectionService(); } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
        return buildScene(scroll);
    }

    @Override protected String getPageTitle() { return "Pre-Rental Inspection"; }

    private VBox buildContent() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // Header
        root.getChildren().addAll(
                UIHelper.pageTitle("Pre-Rental Digital Inspection"),
                UIHelper.pageSubtitle("Review the equipment condition and provide your digital sign-off before collection")
        );

        // Progress indicator
        HBox progress = buildProgressIndicator();
        root.getChildren().add(progress);

        // Content area (changes per step)
        contentArea = new VBox(16);
        root.getChildren().add(contentArea);

        // Message
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);
        root.getChildren().add(messageLabel);

        // Load / initiate inspection
        initInspection();
        return root;
    }

    private HBox buildProgressIndicator() {
        HBox bar = new HBox(0);
        bar.setAlignment(Pos.CENTER);
        String[] steps = {"Load Inspection", "Review Condition", "Confirm & Sign"};
        for (int i = 0; i < steps.length; i++) {
            boolean done    = i < currentStep;
            boolean current = i == currentStep;
            Label stepLabel = new Label((i + 1) + "  " + steps[i]);
            stepLabel.setStyle("-fx-padding: 10 24; -fx-background-radius: 8;" +
                    (current ? " -fx-background-color: #F5A62320; -fx-text-fill: #F5A623; -fx-font-weight: bold;" :
                            done    ? " -fx-background-color: #2ECC7120; -fx-text-fill: #2ECC71;" :
                                    " -fx-background-color: #1A1E2A; -fx-text-fill: #555D72;"));
            if (i < steps.length - 1) {
                Label arrow = new Label("  →  ");
                arrow.setStyle("-fx-text-fill: #2A2F3E;");
                bar.getChildren().addAll(stepLabel, arrow);
            } else {
                bar.getChildren().add(stepLabel);
            }
        }
        return bar;
    }

    private void initInspection() {
        String customerId = SessionManager.getInstance().getCurrentUserId();

        // Try to initiate — if already exists, retrieve
        ServiceResult<InspectionRecord> result =
                inspectionService.initiatePreRentalInspection(agreementId, customerId);

        if (result.isSuccess()) {
            currentRecord = result.getData();
            showStep1();
        } else {
            showMsg(result.getMessage(), false);
        }
    }

    // ── Step 1: Equipment Condition Summary ────────────────────────────────────
    private void showStep1() {
        currentStep = 0;
        contentArea.getChildren().clear();

        if (currentRecord == null) {
            contentArea.getChildren().add(UIHelper.errorAlert("Could not load inspection record."));
            return;
        }

        VBox conditionCard = new VBox(16);
        conditionCard.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 28;
            """);

        Label cardTitle = UIHelper.sectionTitle("Equipment Condition Report");
        conditionCard.getChildren().addAll(cardTitle, UIHelper.divider());

        // Condition summary
        Label condLabel = UIHelper.mutedLabel("RECORDED CONDITION");
        Label condValue = new Label(currentRecord.getConditionBefore() != null
                ? currentRecord.getConditionBefore() : "Good condition — no known issues.");
        condValue.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px;");
        condValue.setWrapText(true);

        // Health score
        HBox healthRow = new HBox(16, UIHelper.mutedLabel("HEALTH SCORE"),
                UIHelper.healthBar(currentRecord.getHealthScoreBefore()));
        healthRow.setAlignment(Pos.CENTER_LEFT);

        // Checklist preview
        Label checklistTitle = UIHelper.sectionTitle("Condition Checklist");
        VBox checklist = new VBox(8);
        if (currentRecord.getChecklist() != null) {
            for (InspectionRecord.ChecklistItem ci : currentRecord.getChecklist()) {
                HBox row = new HBox(12);
                Label icon = new Label(ci.getResult().equals("PASS") ? "✓" : "!");
                icon.setStyle("-fx-text-fill: " + (ci.getResult().equals("PASS") ?
                        GearGuardStyles.SUCCESS : GearGuardStyles.WARNING) + "; -fx-font-weight: bold;");
                Label item = new Label(ci.getItemLabel());
                item.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px;");
                row.getChildren().addAll(icon, item);
                checklist.getChildren().add(row);
            }
        }

        // Defect flag area
        Label defectTitle = UIHelper.mutedLabel("NOTICE AN UNDOCUMENTED DEFECT?");
        TextArea defectArea = new TextArea();
        defectArea.setPromptText("Describe any defects not listed above (optional)...");
        defectArea.setPrefRowCount(3);
        defectArea.setMaxWidth(Double.MAX_VALUE);

        conditionCard.getChildren().addAll(
                condLabel, condValue, UIHelper.divider(),
                healthRow, UIHelper.divider(),
                checklistTitle, checklist, UIHelper.divider(),
                defectTitle, defectArea
        );

        Button nextBtn = UIHelper.primaryBtn("I have reviewed the condition  →");
        nextBtn.setMaxWidth(Double.MAX_VALUE);
        nextBtn.setPrefHeight(44);
        nextBtn.setOnAction(e -> {
            String flagged = defectArea.getText().trim();
            if (!flagged.isEmpty() && currentRecord != null) {
                currentRecord.setNotes("Customer flagged: " + flagged);
            }
            showStep2(defectArea.getText());
        });

        Button backBtn = UIHelper.secondaryBtn("← Back to Reservations");
        backBtn.setOnAction(e -> NavigationManager.getInstance().showMyReservations());

        contentArea.getChildren().addAll(conditionCard, nextBtn, backBtn);
    }

    // ── Step 2: Digital Sign-Off ───────────────────────────────────────────────
    private void showStep2(String flaggedDefects) {
        currentStep = 2;
        contentArea.getChildren().clear();

        VBox signCard = new VBox(20);
        signCard.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #F5A62340;
            -fx-border-width: 1.5;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 28;
            """);

        Label cardTitle = UIHelper.sectionTitle("Digital Sign-Off");
        Label infoText = new Label(
                "By signing below, you confirm that you have reviewed the equipment condition " +
                        "documented above and agree that it accurately reflects the state of the equipment " +
                        "at the time of collection. Any damage not documented here was pre-existing.");
        infoText.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 12px;");
        infoText.setWrapText(true);

        // Typed name confirmation
        TextField signatureField = new TextField();
        signatureField.setPromptText("Type your full name as your digital signature");
        signatureField.setMaxWidth(Double.MAX_VALUE);

        // Checkbox agreement
        CheckBox agreeCheck = new CheckBox(
                "I have physically inspected the equipment and confirm the documented condition is accurate.");
        agreeCheck.setWrapText(true);

        // Summary
        Label summaryTitle = UIHelper.mutedLabel("INSPECTION SUMMARY");
        Label summaryText = new Label("Agreement ID: " + agreementId +
                "\nInspection Record: " + (currentRecord != null ? currentRecord.getRecordId() : "N/A") +
                "\nDate/Time: " + java.time.LocalDateTime.now().toString().replace("T", " ").substring(0, 19) +
                (flaggedDefects != null && !flaggedDefects.isEmpty()
                        ? "\n\n⚠ Flagged defect: " + flaggedDefects : ""));
        summaryText.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 12px;");
        summaryText.setWrapText(true);

        Button signBtn = UIHelper.primaryBtn("✓  Submit Digital Sign-Off");
        signBtn.setMaxWidth(Double.MAX_VALUE);
        signBtn.setPrefHeight(46);

        signBtn.setOnAction(e -> {
            if (!agreeCheck.isSelected()) {
                showMsg("Please check the agreement box to continue.", false);
                return;
            }
            if (signatureField.getText().trim().length() < 3) {
                showMsg("Please enter your full name as your digital signature.", false);
                return;
            }

            String meta = "{\"signature\":\"" + signatureField.getText().trim() +
                    "\",\"timestamp\":\"" + java.time.LocalDateTime.now() + "\"}";

            ServiceResult<InspectionRecord> result = inspectionService.signOffPreRentalInspection(
                    currentRecord.getRecordId(),
                    SessionManager.getInstance().getCurrentUserId(),
                    signatureField.getText().trim(),
                    meta,
                    flaggedDefects);

            if (result.isSuccess()) {
                showConfirmation(result.getMessage());
            } else {
                showMsg(result.getMessage(), false);
            }
        });

        signCard.getChildren().addAll(
                cardTitle, UIHelper.divider(),
                infoText, UIHelper.divider(),
                summaryTitle, summaryText, UIHelper.divider(),
                UIHelper.labeledField("Digital Signature", signatureField),
                agreeCheck, signBtn
        );

        contentArea.getChildren().add(signCard);
    }

    private void showConfirmation(String message) {
        contentArea.getChildren().clear();

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setStyle("""
            -fx-background-color: #2ECC7110;
            -fx-border-color: #2ECC7140;
            -fx-border-radius: 16; -fx-background-radius: 16;
            -fx-padding: 48;
            """);

        Label icon = new Label("✓");
        icon.setStyle("-fx-font-size: 56px; -fx-text-fill: #2ECC71;");
        Label title = new Label("Inspection Signed Off!");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label msg = new Label(message);
        msg.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 13px;");
        msg.setWrapText(true);
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Button doneBtn = UIHelper.primaryBtn("Done — Back to Reservations");
        doneBtn.setOnAction(e -> NavigationManager.getInstance().showMyReservations());

        box.getChildren().addAll(icon, title, msg, doneBtn);
        contentArea.getChildren().add(box);
    }

    private void showMsg(String text, boolean ok) {
        messageLabel.setText(text);
        messageLabel.setStyle(ok
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; -fx-padding: 8 12; -fx-border-radius: 6; -fx-background-radius: 6;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; -fx-padding: 8 12; -fx-border-radius: 6; -fx-background-radius: 6;");
        messageLabel.setVisible(true);
    }
}