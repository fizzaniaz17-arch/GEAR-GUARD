package com.gearguard.ui.screens;

import com.gearguard.model.*;
import com.gearguard.service.ReservationService;
import com.gearguard.ui.GearGuardStyles;
import com.gearguard.ui.NavigationManager;
import com.gearguard.ui.UIHelper;
import com.gearguard.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.List;

/**
 * Displays reservations for customer or all reservations for staff.
 * Provides quick actions: start inspection, mark returned, etc.
 */
public class MyReservationsScreen extends BaseLayout {

    private ReservationService reservationService;
    private VBox contentList;

    public MyReservationsScreen() {
        activeNav = "reservations";
        try { reservationService = new ReservationService(); } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        ScrollPane scroll = new ScrollPane(buildContent());
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
        return buildScene(scroll);
    }

    @Override protected String getPageTitle() {
        return SessionManager.getInstance().isStaff() ? "All Reservations" : "My Reservations";
    }

    private VBox buildContent() {
        VBox root = new VBox(24);
        root.setPadding(new Insets(28, 36, 28, 36));
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // Header
        boolean isStaff = SessionManager.getInstance().isStaff();
        root.getChildren().addAll(
                UIHelper.pageTitle(isStaff ? "All Reservations" : "My Reservations"),
                UIHelper.pageSubtitle(isStaff
                        ? "Manage equipment pickups, returns, and inspections"
                        : "Track your rental history and manage active bookings")
        );

        // Content list
        contentList = new VBox(12);
        root.getChildren().add(contentList);
        loadReservations();

        return root;
    }

    private void loadReservations() {
        contentList.getChildren().clear();
        try {
            SessionManager session = SessionManager.getInstance();
            List<RentalAgreement> agreements = session.isStaff()
                    ? reservationService.getAllReservations()
                    : reservationService.getCustomerReservations(session.getCurrentUserId());

            if (agreements.isEmpty()) {
                contentList.getChildren().add(UIHelper.infoAlert(
                        "No reservations found. Browse equipment to make your first booking!"));
                return;
            }

            for (RentalAgreement ag : agreements) {
                contentList.getChildren().add(buildAgreementCard(ag));
            }
        } catch (Exception e) {
            contentList.getChildren().add(UIHelper.errorAlert("Error loading reservations: " + e.getMessage()));
        }
    }

    private VBox buildAgreementCard(RentalAgreement ag) {
        VBox card = new VBox(12);
        card.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 20 24;
            """);

        // ── Top row: ID + status ──────────────────────────────────────────────
        Label idLabel = new Label(ag.getAgreementId());
        idLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label statusBadge = UIHelper.statusBadge(ag.getStatus().name().replace("_", " "));

        HBox topRow = new HBox(UIHelper.hSpacer());
        topRow.getChildren().addAll(0, java.util.List.of(idLabel));
        topRow.getChildren().addAll(statusBadge);
        topRow.setAlignment(Pos.CENTER_LEFT);
        HBox idStatus = new HBox(12, idLabel, UIHelper.hSpacer(), statusBadge);

        // ── Detail row ────────────────────────────────────────────────────────
        HBox details = new HBox(32);
        details.setAlignment(Pos.CENTER_LEFT);
        details.getChildren().addAll(
                infoChip("📅 Period", ag.getStartDate().toLocalDate() + " → " + ag.getEndDate().toLocalDate()),
                infoChip("💰 Total", "$" + (ag.getTotalCost() != null ? ag.getTotalCost() : "0")),
                infoChip("🔒 Deposit", "$" + (ag.getDepositAmount() != null ? ag.getDepositAmount() : "0") +
                        (ag.isDepositPaid() ? " ✓ Paid" : " ⚠ Unpaid")),
                infoChip("🎒 Items", ag.getEquipmentItemIds().size() + " item(s)")
        );

        // ── Action buttons ────────────────────────────────────────────────────
        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        buildActionButtons(ag, actions);

        card.getChildren().addAll(idStatus, details, UIHelper.divider(), actions);
        return card;
    }

    private void buildActionButtons(RentalAgreement ag, HBox actions) {
        boolean isStaff = SessionManager.getInstance().isStaff();
        RentalAgreement.AgreementStatus status = ag.getStatus();

        // Customer actions
        if (!isStaff) {
            if (status == RentalAgreement.AgreementStatus.PICKUP_READY ||
                    status == RentalAgreement.AgreementStatus.CONFIRMED) {
                Button inspectBtn = UIHelper.secondaryBtn("📝 Sign Inspection");
                inspectBtn.getStyleClass().add("btn-small");
                inspectBtn.setOnAction(e ->
                        NavigationManager.getInstance().showPreRentalInspection(ag.getAgreementId()));
                actions.getChildren().add(inspectBtn);
            }
            if (status == RentalAgreement.AgreementStatus.PENALTY_ISSUED) {
                Button disputeBtn = UIHelper.dangerBtn("⚖ Dispute Penalty");
                disputeBtn.getStyleClass().add("btn-small");
                // Find penalty id — pass agreement id for lookup
                disputeBtn.setOnAction(e ->
                        NavigationManager.getInstance().showDamageDispute(ag.getAgreementId()));
                actions.getChildren().add(disputeBtn);
            }
        }

        // Staff actions
        if (isStaff) {
            if (status == RentalAgreement.AgreementStatus.CONFIRMED ||
                    status == RentalAgreement.AgreementStatus.PICKUP_READY ||
                    status == RentalAgreement.AgreementStatus.INSPECTION_APPROVED) {
                Button pickupBtn = UIHelper.successBtn("▶ Mark Picked Up");
                pickupBtn.getStyleClass().add("btn-small");
                pickupBtn.setOnAction(e -> {
                    reservationService.markAsPickedUp(ag.getAgreementId());
                    loadReservations();
                });
                actions.getChildren().add(pickupBtn);
            }
            if (status == RentalAgreement.AgreementStatus.IN_USE) {
                Button returnBtn = UIHelper.secondaryBtn("↩ Mark Returned");
                returnBtn.getStyleClass().add("btn-small");
                returnBtn.setOnAction(e -> {
                    reservationService.markAsReturned(ag.getAgreementId());
                    loadReservations();
                });
                actions.getChildren().add(returnBtn);
            }
            if (status == RentalAgreement.AgreementStatus.RETURNED) {
                Button inspectBtn = UIHelper.primaryBtn("🔬 Perform Inspection");
                inspectBtn.getStyleClass().add("btn-small");
                inspectBtn.setOnAction(e ->
                        NavigationManager.getInstance().showReturnInspection());
                actions.getChildren().add(inspectBtn);
            }
        }

        if (actions.getChildren().isEmpty()) {
            actions.getChildren().add(UIHelper.mutedLabel("No actions available for this status."));
        }
    }

    private VBox infoChip(String label, String value) {
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 10px; -fx-text-fill: #555D72;");
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 12px; -fx-text-fill: #F0F2F8;");
        return new VBox(2, lbl, val);
    }
}