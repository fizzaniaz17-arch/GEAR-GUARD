package com.gearguard.ui.screens;

import com.gearguard.model.*;
import com.gearguard.service.DisputeService;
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

public class DamageDisputeScreen extends BaseLayout {

    private final String penaltyOrAgreementId;
    private DisputeService     disputeService;
    private InspectionService  inspectionService;
    private ReservationService reservationService;
    private VBox               contentArea;
    private Label              messageLabel;

    public DamageDisputeScreen(String penaltyOrAgreementId) {
        activeNav = "disputes";
        this.penaltyOrAgreementId = penaltyOrAgreementId;
        try {
            disputeService     = new DisputeService();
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

    @Override protected String getPageTitle() {
        return SessionManager.getInstance().isStaff() ? "Manage Disputes" : "Damage Disputes";
    }

    private VBox buildContent() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        boolean isStaff = SessionManager.getInstance().isStaff();

        root.getChildren().addAll(
                UIHelper.pageTitle(isStaff ? "Dispute Management" : "Damage Disputes"),
                UIHelper.pageSubtitle(isStaff
                        ? "Review and resolve customer-submitted damage disputes"
                        : "Contest a damage penalty by submitting your evidence and explanation")
        );

        contentArea  = new VBox(16);
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);

        root.getChildren().addAll(contentArea, messageLabel);

        if (penaltyOrAgreementId != null && !isStaff) buildDisputeForm(penaltyOrAgreementId);
        else                                           buildDisputeList(isStaff);

        return root;
    }

    // ── Dispute list ──────────────────────────────────────────────────────────
    private void buildDisputeList(boolean isStaff) {
        contentArea.getChildren().clear();
        try {
            String customerId = SessionManager.getInstance().getCurrentUserId();
            List<DamageDispute> disputes = isStaff
                    ? disputeService.getAllDisputes()
                    : disputeService.getDisputesForCustomer(customerId);

            if (disputes.isEmpty()) {
                VBox emptyBox = new VBox(12);
                emptyBox.setAlignment(Pos.CENTER);
                emptyBox.setStyle("""
                    -fx-background-color: #1A1E2A;
                    -fx-border-color: #2A2F3E;
                    -fx-border-radius: 12; -fx-background-radius: 12;
                    -fx-padding: 48;
                    """);
                Label icon = new Label("⚖");
                icon.setStyle("-fx-font-size: 40px;");
                Label msg = new Label(isStaff
                        ? "No disputes have been submitted yet."
                        : "You have no active damage disputes.");
                msg.setStyle("-fx-text-fill: #8891A8;");
                emptyBox.getChildren().addAll(icon, msg);
                if (!isStaff) {
                    Button btn = UIHelper.secondaryBtn("Check My Penalties");
                    btn.setOnAction(e -> buildPenaltySelector());
                    emptyBox.getChildren().add(btn);
                }
                contentArea.getChildren().add(emptyBox);
                return;
            }

            for (DamageDispute d : disputes)
                contentArea.getChildren().add(buildDisputeCard(d, isStaff));

        } catch (Exception e) {
            contentArea.getChildren().add(UIHelper.errorAlert("Error: " + e.getMessage()));
        }

        if (!isStaff) {
            Button newBtn = UIHelper.secondaryBtn("+ File a New Dispute");
            newBtn.setOnAction(e -> buildPenaltySelector());
            contentArea.getChildren().add(newBtn);
        }
    }

    // ── Penalty selector ──────────────────────────────────────────────────────
    private void buildPenaltySelector() {
        contentArea.getChildren().clear();
        try {
            List<DamagePenalty> penalties =
                    inspectionService.getPenaltiesForCustomer(SessionManager.getInstance().getCurrentUserId());

            if (penalties.isEmpty()) {
                contentArea.getChildren().add(
                        UIHelper.infoAlert("You have no outstanding damage penalties to dispute."));
                return;
            }

            VBox card = new VBox(14);
            card.setStyle("""
                -fx-background-color: #1A1E2A;
                -fx-border-color: #2A2F3E;
                -fx-border-radius: 12; -fx-background-radius: 12;
                -fx-padding: 24;
                """);
            card.getChildren().addAll(UIHelper.sectionTitle("Select a Penalty to Dispute"), UIHelper.divider());
            for (DamagePenalty p : penalties) card.getChildren().add(buildPenaltyRow(p));

            Button backBtn = UIHelper.secondaryBtn("← Back");
            backBtn.setOnAction(e -> buildDisputeList(false));
            contentArea.getChildren().addAll(card, backBtn);

        } catch (Exception e) {
            contentArea.getChildren().add(UIHelper.errorAlert("Error: " + e.getMessage()));
        }
    }

    private HBox buildPenaltyRow(DamagePenalty penalty) {
        Label id     = new Label(penalty.getPenaltyId());
        id.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label dmg    = new Label(penalty.getDamageType());
        dmg.setStyle("-fx-font-size: 12px; -fx-text-fill: #8891A8;");
        Label amount = new Label("$" + (penalty.getAmount() != null ? penalty.getAmount() : "0"));
        amount.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #E74C3C;");
        Label status = UIHelper.statusBadge(penalty.getPenaltyStatus().name().replace("_", " "));

        Button disputeBtn = UIHelper.dangerBtn("⚖ Dispute This");
        disputeBtn.getStyleClass().add("btn-small");
        disputeBtn.setDisable(penalty.getPenaltyStatus() == DamagePenalty.PenaltyStatus.ON_HOLD ||
                penalty.getPenaltyStatus() == DamagePenalty.PenaltyStatus.WAIVED);
        disputeBtn.setOnAction(e -> buildDisputeForm(penalty.getPenaltyId()));

        HBox row = new HBox(16, new VBox(3, id, dmg), UIHelper.hSpacer(), amount, status, disputeBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 8; -fx-background-radius: 8;
            -fx-padding: 12 16;
            """);
        return row;
    }

    // ── Dispute form ──────────────────────────────────────────────────────────
    private void buildDisputeForm(String id) {
        contentArea.getChildren().clear();

        DamagePenalty penalty  = null;
        String penaltyId       = null;

        try {
            List<DamagePenalty> penalties =
                    inspectionService.getPenaltiesForCustomer(SessionManager.getInstance().getCurrentUserId());
            for (DamagePenalty p : penalties) {
                if (p.getPenaltyId().equals(id) || p.getAgreementId().equals(id)) {
                    penalty   = p;
                    penaltyId = p.getPenaltyId();
                    break;
                }
            }
        } catch (Exception e) {
            contentArea.getChildren().add(UIHelper.errorAlert("Error: " + e.getMessage()));
            return;
        }

        if (penalty == null) {
            contentArea.getChildren().add(UIHelper.infoAlert("No disputable penalty found."));
            Button back = UIHelper.secondaryBtn("← Back");
            back.setOnAction(e -> buildDisputeList(false));
            contentArea.getChildren().add(back);
            return;
        }

        contentArea.getChildren().add(buildPenaltyContextCard(penalty));

        // Form card
        VBox formCard = new VBox(16);
        formCard.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 28;
            """);
        formCard.getChildren().addAll(UIHelper.sectionTitle("Your Dispute"), UIHelper.divider());

        TextArea descArea = new TextArea();
        descArea.setPromptText("Explain why you believe this penalty was incorrectly applied. Minimum 50 characters…");
        descArea.setPrefRowCount(6);
        descArea.setMaxWidth(Double.MAX_VALUE);

        Label charCount = new Label("0 / 2000 characters  (minimum 50)");
        charCount.setStyle("-fx-font-size: 11px; -fx-text-fill: #555D72;");
        descArea.textProperty().addListener((obs, o, nv) -> {
            int len = nv.length();
            charCount.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                    (len < 50 || len > 2000 ? GearGuardStyles.ERROR : GearGuardStyles.SUCCESS) + ";");
            charCount.setText(len + " / 2000 characters" + (len < 50 ? "  (minimum 50)" : "  ✓"));
        });

        formCard.getChildren().addAll(UIHelper.labeledField("Dispute Description", descArea), charCount);
        formCard.getChildren().addAll(UIHelper.divider(), UIHelper.sectionTitle("Evidence Files"));
        formCard.getChildren().add(UIHelper.mutedLabel(
                "Accepted formats: JPEG, PNG, MP4, MOV, PDF  |  Max: 10 MB (images), 50 MB (video)"));

        VBox evidenceList  = new VBox(8);
        List<String> evidenceFiles = new ArrayList<>();

        Button addBtn = UIHelper.secondaryBtn("+ Add Evidence File");
        addBtn.setOnAction(e -> {
            javafx.stage.FileChooser chooser = new javafx.stage.FileChooser();
            chooser.setTitle("Select Evidence File");
            chooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter(
                    "Evidence Files", "*.jpg", "*.jpeg", "*.png", "*.mp4", "*.mov", "*.pdf"));
            java.io.File file = chooser.showOpenDialog(NavigationManager.getInstance().getStage());
            if (file != null) {
                ServiceResult<String> val = disputeService.validateEvidenceFile(file.getName(), file.length());
                if (val.isSuccess()) {
                    evidenceFiles.add(file.getAbsolutePath());
                    Label lbl = new Label("✓  " + file.getName() +
                            "  (" + String.format("%.1f", file.length() / 1024.0 / 1024.0) + " MB)");
                    lbl.setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 12px;");
                    evidenceList.getChildren().add(lbl);
                } else {
                    showMsg(val.getMessage(), false);
                }
            }
        });

        formCard.getChildren().addAll(addBtn, evidenceList, UIHelper.divider());

        CheckBox physicalCheck = new CheckBox("  I have physical evidence to provide to the shop in person");
        physicalCheck.setStyle("-fx-text-fill: #F0F2F8;");
        TextArea physicalDescArea = new TextArea();
        physicalDescArea.setPromptText("Describe what physical evidence you will provide…");
        physicalDescArea.setPrefRowCount(2);
        physicalDescArea.setDisable(true);
        physicalCheck.selectedProperty().addListener((obs, o, sel) -> physicalDescArea.setDisable(!sel));

        formCard.getChildren().addAll(physicalCheck,
                UIHelper.labeledField("Physical Evidence Description", physicalDescArea));

        contentArea.getChildren().add(formCard);

        String finalPenaltyId = penaltyId;
        Button saveDraftBtn   = UIHelper.secondaryBtn("💾 Save Draft");
        Button submitBtn      = UIHelper.primaryBtn("⚖  Submit Dispute");
        submitBtn.setPrefHeight(44);
        Button cancelBtn      = UIHelper.secondaryBtn("← Cancel");
        cancelBtn.setOnAction(e -> buildDisputeList(false));

        saveDraftBtn.setOnAction(e -> {
            ServiceResult<DamageDispute> r = disputeService.saveDraft(
                    finalPenaltyId, SessionManager.getInstance().getCurrentUserId(),
                    descArea.getText(), evidenceFiles,
                    physicalCheck.isSelected(), physicalDescArea.getText());
            showMsg(r.isSuccess() ? "Draft saved." : r.getMessage(), r.isSuccess());
        });

        submitBtn.setOnAction(e -> {
            ServiceResult<DamageDispute> draft = disputeService.saveDraft(
                    finalPenaltyId, SessionManager.getInstance().getCurrentUserId(),
                    descArea.getText(), evidenceFiles,
                    physicalCheck.isSelected(), physicalDescArea.getText());
            if (draft.isFailure()) { showMsg(draft.getMessage(), false); return; }

            ServiceResult<DamageDispute> submit = disputeService.submitDispute(draft.getData().getDisputeId());
            if (submit.isSuccess()) showSubmitConfirmation(submit.getData());
            else                   showMsg(submit.getMessage(), false);
        });

        HBox btnRow = new HBox(12, saveDraftBtn, UIHelper.hSpacer(), cancelBtn, submitBtn);
        btnRow.setAlignment(Pos.CENTER_LEFT);
        contentArea.getChildren().add(btnRow);
    }

    private VBox buildPenaltyContextCard(DamagePenalty penalty) {
        VBox card = new VBox(12);
        card.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #E74C3C30;
            -fx-border-width: 1.5;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 20 24;
            """);
        card.getChildren().addAll(UIHelper.sectionTitle("Penalty Being Disputed"), UIHelper.divider());

        HBox row = new HBox(40);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getChildren().addAll(
                infoCol("Penalty ID",  penalty.getPenaltyId()),
                infoCol("Agreement",   penalty.getAgreementId()),
                infoCol("Damage Type", penalty.getDamageType() != null ? penalty.getDamageType() : "—"),
                infoCol("Amount",      "$" + (penalty.getAmount() != null ? penalty.getAmount() : "0")),
                infoCol("Status",      penalty.getPenaltyStatus().name().replace("_", " "))
        );
        card.getChildren().add(row);

        Label note = new Label("ℹ  Upon submission, this penalty will be placed ON HOLD pending review.");
        note.setStyle("-fx-text-fill: #3498DB; -fx-font-size: 12px;");
        note.setWrapText(true);
        card.getChildren().add(note);
        return card;
    }

    // ── Dispute card (list) ───────────────────────────────────────────────────
    private VBox buildDisputeCard(DamageDispute dispute, boolean isStaff) {
        VBox card = new VBox(12);
        card.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 20 24;
            """);

        Label id     = new Label(dispute.getDisputeId());
        id.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label status = UIHelper.statusBadge(dispute.getStatus().name().replace("_", " "));
        HBox topRow  = new HBox(12, id, UIHelper.hSpacer(), status);
        topRow.setAlignment(Pos.CENTER_LEFT);

        HBox details = new HBox(32);
        details.setAlignment(Pos.CENTER_LEFT);
        details.getChildren().addAll(
                infoCol("Agreement", dispute.getAgreementId()),
                infoCol("Penalty",   dispute.getPenaltyId()),
                infoCol("Submitted", dispute.getSubmittedAt() != null
                        ? dispute.getSubmittedAt().toLocalDate().toString() : "Draft"),
                infoCol("Evidence",  dispute.getEvidenceUrls().size() + " file(s)")
        );

        card.getChildren().addAll(topRow, details);

        if (dispute.getDescription() != null && !dispute.getDescription().isEmpty()) {
            Label preview = new Label(dispute.getDescription().length() > 140
                    ? dispute.getDescription().substring(0, 138) + "…" : dispute.getDescription());
            preview.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 12px;");
            preview.setWrapText(true);
            card.getChildren().addAll(UIHelper.divider(), preview);
        }

        if (isStaff && dispute.getStatus() == DamageDispute.DisputeStatus.UNDER_REVIEW) {
            card.getChildren().addAll(UIHelper.divider(), buildStaffResolutionRow(dispute));
        }

        if (dispute.getResolutionNote() != null && !dispute.getResolutionNote().isEmpty()) {
            Label resNote = new Label("Resolution: " + dispute.getResolutionNote());
            resNote.setStyle("-fx-text-fill: #2ECC71; -fx-font-size: 12px;");
            resNote.setWrapText(true);
            card.getChildren().addAll(UIHelper.divider(), resNote);
        }

        return card;
    }

    private HBox buildStaffResolutionRow(DamageDispute dispute) {
        TextArea noteArea = new TextArea();
        noteArea.setPromptText("Enter resolution note…");
        noteArea.setPrefRowCount(2);
        noteArea.setPrefWidth(300);

        Button upholdBtn   = UIHelper.dangerBtn("Uphold Penalty");
        Button overturnBtn = UIHelper.successBtn("Waive Penalty");
        upholdBtn.getStyleClass().add("btn-small");
        overturnBtn.getStyleClass().add("btn-small");

        upholdBtn.setOnAction(e -> {
            ServiceResult<DamageDispute> r = disputeService.resolveDispute(
                    dispute.getDisputeId(), DamageDispute.DisputeStatus.RESOLVED_UPHELD, noteArea.getText());
            showMsg(r.isSuccess() ? "Dispute upheld." : r.getMessage(), r.isSuccess());
            buildDisputeList(true);
        });

        overturnBtn.setOnAction(e -> {
            ServiceResult<DamageDispute> r = disputeService.resolveDispute(
                    dispute.getDisputeId(), DamageDispute.DisputeStatus.RESOLVED_OVERTURNED, noteArea.getText());
            showMsg(r.isSuccess() ? "Penalty waived." : r.getMessage(), r.isSuccess());
            buildDisputeList(true);
        });

        HBox row = new HBox(12, UIHelper.mutedLabel("RESOLUTION:"), noteArea, upholdBtn, overturnBtn);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ── Submit confirmation ───────────────────────────────────────────────────
    private void showSubmitConfirmation(DamageDispute dispute) {
        contentArea.getChildren().clear();

        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setStyle("""
            -fx-background-color: #2ECC7110;
            -fx-border-color: #2ECC7140;
            -fx-border-radius: 16; -fx-background-radius: 16;
            -fx-padding: 48;
            """);

        Label icon  = new Label("⚖");
        icon.setStyle("-fx-font-size: 52px;");
        Label title = new Label("Dispute Submitted Successfully");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label caseId = new Label("Case ID: " + dispute.getDisputeId());
        caseId.setStyle("-fx-font-size: 16px; -fx-text-fill: #F5A623; -fx-font-weight: bold;");
        Label info = new Label(
                "Your dispute has been registered. The penalty is ON HOLD.\n" +
                        "The shop owner has been notified and will review your case.");
        info.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 13px;");
        info.setWrapText(true);
        info.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        info.setMaxWidth(500);

        Button doneBtn = UIHelper.primaryBtn("Back to Disputes");
        doneBtn.setOnAction(e -> buildDisputeList(false));

        box.getChildren().addAll(icon, title, caseId, info, doneBtn);
        contentArea.getChildren().add(box);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private VBox infoCol(String label, String value) {
        Label lbl = new Label(label.toUpperCase());
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #555D72;");
        Label val = new Label(value != null ? value : "—");
        val.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 12px;");
        return new VBox(2, lbl, val);
    }

    private void showMsg(String text, boolean ok) {
        messageLabel.setText(text);
        messageLabel.setStyle(ok
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; -fx-border-color: #2ECC7140; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 14;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; -fx-border-color: #E74C3C40; -fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 10 14;");
        messageLabel.setVisible(true);
    }
}