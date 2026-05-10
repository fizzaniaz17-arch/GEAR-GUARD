package com.gearguard.ui.screens;

import com.gearguard.model.*;
import com.gearguard.service.InspectionService;
import com.gearguard.service.ReservationService;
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

import java.util.ArrayList;
import java.util.List;

public class ReturnInspectionScreen extends BaseLayout {

    private InspectionService   inspectionService;
    private ReservationService  reservationService;
    private ComboBox<String>    agreementCombo;
    private VBox                checklistArea;
    private Spinner<Integer>    healthSpinner;
    private TextArea            conditionAfterArea;
    private TextArea            notesArea;
    private CheckBox            damageCheck;
    private TextArea            damageDescArea;
    private Label               messageLabel;
    private InspectionRecord    currentRecord;
    private List<InspectionRecord.ChecklistItem> checklistItems = new ArrayList<>();

    public ReturnInspectionScreen() {
        activeNav = "inspection";
        try {
            inspectionService  = new InspectionService();
            reservationService = new ReservationService();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
        return buildScene(scroll);
    }

    @Override protected String getPageTitle() { return "Technical Return Inspection"; }

    private VBox buildContent() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        root.getChildren().addAll(
                UIHelper.pageTitle("Technical Return Inspection"),
                UIHelper.pageSubtitle("Work through the item-specific checklist and record findings after equipment return")
        );

        root.getChildren().add(buildSelectAgreementCard());

        checklistArea = new VBox(16);
        root.getChildren().add(checklistArea);

        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);
        root.getChildren().add(messageLabel);

        return root;
    }

    private VBox buildSelectAgreementCard() {
        VBox card = new VBox(14);
        card.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        card.getChildren().addAll(UIHelper.sectionTitle("Select Returned Agreement"), UIHelper.divider());

        agreementCombo = new ComboBox<>();
        agreementCombo.setPromptText("Choose a returned / in-use rental agreement…");
        agreementCombo.setMaxWidth(Double.MAX_VALUE);

        try {
            List<RentalAgreement> agreements = reservationService.getAllActiveReservations();
            for (RentalAgreement ag : agreements) {
                agreementCombo.getItems().add(
                        ag.getAgreementId() + "  [" + ag.getStatus().name().replace("_", " ") + "]  " +
                                ag.getStartDate().toLocalDate() + " → " + ag.getEndDate().toLocalDate());
            }
            agreementCombo.setUserData(agreements);
        } catch (Exception e) {
            card.getChildren().add(UIHelper.errorAlert("Error loading agreements: " + e.getMessage()));
        }

        Button loadBtn = UIHelper.primaryBtn("Load Inspection Checklist");
        loadBtn.setOnAction(e -> loadChecklist());

        card.getChildren().addAll(UIHelper.labeledField("Rental Agreement", agreementCombo), loadBtn);
        return card;
    }

    @SuppressWarnings("unchecked")
    private void loadChecklist() {
        checklistArea.getChildren().clear();

        int selectedIdx = agreementCombo.getSelectionModel().getSelectedIndex();
        if (selectedIdx < 0) { showMsg("Please select an agreement first.", false); return; }

        List<RentalAgreement> agreements = (List<RentalAgreement>) agreementCombo.getUserData();
        if (agreements == null || selectedIdx >= agreements.size()) return;

        RentalAgreement ag = agreements.get(selectedIdx);
        String staffId = SessionManager.getInstance().getCurrentUserId();

        ServiceResult<InspectionRecord> result =
                inspectionService.initiateReturnInspection(ag.getAgreementId(), staffId);

        if (result.isFailure()) { showMsg(result.getMessage(), false); return; }

        currentRecord = result.getData();
        checklistItems = new ArrayList<>(currentRecord.getChecklist());

        checklistArea.getChildren().add(buildBaselineCard(ag));
        checklistArea.getChildren().add(buildChecklistCard());
        checklistArea.getChildren().add(buildFindingsCard());

        Button submitBtn = UIHelper.primaryBtn("Complete Return Inspection");
        submitBtn.setMaxWidth(Double.MAX_VALUE);
        submitBtn.setPrefHeight(46);
        submitBtn.setOnAction(e -> handleSubmit());

        Button cancelBtn = UIHelper.secondaryBtn("← Cancel");
        cancelBtn.setOnAction(ev -> checklistArea.getChildren().clear());

        HBox btnRow = new HBox(12, submitBtn, cancelBtn);
        HBox.setHgrow(submitBtn, Priority.ALWAYS);
        checklistArea.getChildren().add(btnRow);

        showMsg("Inspection record initialised. Work through each checklist item.", true);
    }

    private VBox buildBaselineCard(RentalAgreement ag) {
        VBox card = new VBox(12);
        card.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #3498DB30;
            -fx-border-width: 1.5;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 20 24;
            """);

        card.getChildren().addAll(UIHelper.sectionTitle("Pre-Rental Baseline"), UIHelper.divider());

        HBox row = new HBox(40);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(
                infoCol("Agreement ID", ag.getAgreementId()),
                infoCol("Rental Period", ag.getStartDate().toLocalDate() + " → " + ag.getEndDate().toLocalDate()),
                infoCol("Baseline Health Score", currentRecord.getHealthScoreBefore() + " / 100"),
                infoCol("Condition at Checkout",
                        currentRecord.getConditionBefore() != null ? currentRecord.getConditionBefore() : "Not recorded")
        );
        card.getChildren().add(row);
        return card;
    }

    private VBox buildChecklistCard() {
        VBox card = new VBox(12);
        card.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        card.getChildren().addAll(
                UIHelper.sectionTitle("Return Checklist"),
                UIHelper.pageSubtitle("Mark each item as PASS, FAIL, or DEFERRED. Add notes where needed."),
                UIHelper.divider()
        );

        for (int i = 0; i < checklistItems.size(); i++) {
            card.getChildren().add(buildChecklistRow(i));
        }
        return card;
    }

    private HBox buildChecklistRow(int index) {
        InspectionRecord.ChecklistItem ci = checklistItems.get(index);

        Label itemLabel = new Label(ci.getItemLabel());
        itemLabel.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px;");
        itemLabel.setPrefWidth(220);

        ToggleGroup tg = new ToggleGroup();
        RadioButton passBtn     = new RadioButton("PASS");
        RadioButton failBtn     = new RadioButton("FAIL");
        RadioButton deferredBtn = new RadioButton("DEFER");
        passBtn.setToggleGroup(tg);
        failBtn.setToggleGroup(tg);
        deferredBtn.setToggleGroup(tg);
        passBtn.setSelected(true);

        tg.selectedToggleProperty().addListener((obs, o, n) -> {
            if (n == passBtn)      ci.setResult("PASS");
            else if (n == failBtn) { ci.setResult("FAIL"); highlightFailed(index); }
            else                   ci.setResult("DEFERRED");
        });

        TextField noteField = new TextField();
        noteField.setPromptText("Note…");
        noteField.setPrefWidth(180);
        noteField.textProperty().addListener((obs, o, nv) -> ci.setNote(nv));

        Label autoBadge = new Label(ci.isAutomated() ? "AUTO" : "MANUAL");
        autoBadge.setStyle(ci.isAutomated()
                ? "-fx-background-color: #3498DB22; -fx-text-fill: #3498DB; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;"
                : "-fx-background-color: #2A2F3E; -fx-text-fill: #555D72; -fx-background-radius: 10; -fx-padding: 2 8; -fx-font-size: 10px;");

        HBox row = new HBox(12, itemLabel, passBtn, failBtn, deferredBtn,
                UIHelper.hSpacer(), autoBadge, noteField);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 12; -fx-background-radius: 8;");
        row.setId("cl-row-" + index);
        return row;
    }

    private void highlightFailed(int index) {
        if (checklistArea.getChildren().size() >= 2) {
            VBox card = (VBox) checklistArea.getChildren().get(1);
            card.getChildren().stream()
                    .filter(n -> ("cl-row-" + index).equals(n.getId()))
                    .findFirst().ifPresent(n -> n.setStyle(
                            "-fx-padding: 8 12; -fx-background-color: #E74C3C12; -fx-background-radius: 8;"));
        }
    }

    private VBox buildFindingsCard() {
        VBox card = new VBox(16);
        card.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        card.getChildren().addAll(UIHelper.sectionTitle("Inspection Findings"), UIHelper.divider());

        healthSpinner = new Spinner<>(0, 100,
                currentRecord != null ? currentRecord.getHealthScoreBefore() : 80);
        healthSpinner.setEditable(true);
        healthSpinner.setPrefWidth(100);

        //card.getChildren().add(UIHelper.labeledField("Post-Inspection Health Score (0–100)", healthSpinner));

        conditionAfterArea = new TextArea();
        conditionAfterArea.setPromptText("Describe the overall condition of the equipment after return…");
        conditionAfterArea.setPrefRowCount(3);
        conditionAfterArea.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().add(UIHelper.labeledField("Condition After Return", conditionAfterArea));

        notesArea = new TextArea();
        notesArea.setPromptText("Additional observations, deferred items, notes for the shop owner…");
        notesArea.setPrefRowCount(3);
        notesArea.setMaxWidth(Double.MAX_VALUE);
        card.getChildren().add(UIHelper.labeledField("Inspector Notes", notesArea));

        damageCheck = new CheckBox("  Damage beyond normal wear detected");
        damageCheck.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px;");

        damageDescArea = new TextArea();
        damageDescArea.setPromptText("Describe the damage in detail. This will be used for penalty calculation…");
        damageDescArea.setPrefRowCount(3);
        damageDescArea.setMaxWidth(Double.MAX_VALUE);
        damageDescArea.setDisable(true);

        damageCheck.selectedProperty().addListener((obs, o, selected) -> {
            damageDescArea.setDisable(!selected);
            card.setStyle(selected ? """
                -fx-background-color: #1A1E2A;
                -fx-border-color: #E74C3C50;
                -fx-border-width: 1.5;
                -fx-border-radius: 12; -fx-background-radius: 12;
                -fx-padding: 24;
                """ : """
                -fx-background-color: #1A1E2A;
                -fx-border-color: #2A2F3E;
                -fx-border-radius: 12; -fx-background-radius: 12;
                -fx-padding: 24;
                """);
        });

        card.getChildren().addAll(
                UIHelper.divider(),
                damageCheck,
                UIHelper.labeledField("Damage Description (required if damage detected)", damageDescArea)
        );

        return card;
    }

    private void handleSubmit() {
        if (currentRecord == null) { showMsg("No inspection record loaded.", false); return; }

        int newHealth    = healthSpinner.getValue();
        String condAfter = conditionAfterArea.getText().trim();
        String notes     = notesArea.getText().trim();
        boolean damaged  = damageCheck.isSelected();
        String dmgDesc   = damageDescArea.getText().trim();

        if (condAfter.isEmpty()) { showMsg("Please describe the condition after return.", false); return; }
        if (damaged && dmgDesc.isEmpty()) { showMsg("Please describe the damage detected.", false); return; }

        ServiceResult<InspectionRecord> result = inspectionService.completeReturnInspection(
                currentRecord.getRecordId(), SessionManager.getInstance().getCurrentUserId(),
                newHealth, condAfter, notes, damaged, dmgDesc, checklistItems);

        if (result.isSuccess()) showCompletionScreen(result.getMessage(), damaged);
        else                    showMsg(result.getMessage(), false);
    }

    private void showCompletionScreen(String message, boolean damaged) {
        checklistArea.getChildren().clear();

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-background-color: " + (damaged ? "#E74C3C10" : "#2ECC7110") +
                "; -fx-border-color: " + (damaged ? "#E74C3C40" : "#2ECC7140") +
                "; -fx-border-radius: 16; -fx-background-radius: 16; -fx-padding: 48;");

        Label icon = new Label(damaged ? "⚠" : "✓");
        icon.setStyle("-fx-font-size: 56px; -fx-text-fill: " +
                (damaged ? GearGuardStyles.ERROR : GearGuardStyles.SUCCESS) + ";");

        Label title = new Label(damaged ? "Damage Detected — Penalty Issued" : "Inspection Complete");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");

        Label msg = new Label(message);
        msg.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 13px;");
        msg.setWrapText(true);
        msg.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        msg.setMaxWidth(500);

        Button doneBtn = UIHelper.primaryBtn("Back to Dashboard");
        doneBtn.setOnAction(e -> NavigationManager.getInstance().showDashboard());

        Button anotherBtn = UIHelper.secondaryBtn("Inspect Another Item");
        anotherBtn.setOnAction(e -> NavigationManager.getInstance().showReturnInspection());

        HBox btnRow = new HBox(12, doneBtn, anotherBtn);
        btnRow.setAlignment(Pos.CENTER);

        box.getChildren().addAll(icon, title, msg, btnRow);
        checklistArea.getChildren().add(box);
        messageLabel.setVisible(false);
    }

    private VBox infoCol(String label, String value) {
        Label lbl = new Label(label.toUpperCase());
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #555D72;");
        Label val = new Label(value);
        val.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px;");
        val.setWrapText(true);
        val.setMaxWidth(200);
        return new VBox(3, lbl, val);
    }

    private void showMsg(String text, boolean ok) {
        messageLabel.setText(text);
        messageLabel.setStyle(ok
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; -fx-border-color: #2ECC7140; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 14;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; -fx-border-color: #E74C3C40; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 14;");
        messageLabel.setVisible(true);
    }
}