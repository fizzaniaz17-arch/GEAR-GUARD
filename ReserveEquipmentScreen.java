package com.gearguard.ui.screens;

import com.gearguard.model.EquipmentItem;
import com.gearguard.model.RentalAgreement;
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
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

/**
 * UC-03 — Reserve Equipment screen.
 */
public class ReserveEquipmentScreen extends BaseLayout {

    private ReservationService reservationService;
    private List<EquipmentItem> allEquipment = new ArrayList<>();
    private Set<String> selectedItemIds = new LinkedHashSet<>();
    private VBox equipmentGrid;
    private Label messageLabel;
    private Label totalCostLabel;
    private DatePicker startPicker;
    private DatePicker endPicker;

    public ReserveEquipmentScreen() {
        activeNav = "reserve";
        try { reservationService = new ReservationService(); } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        Scene scene = buildScene(buildContent());
        return scene;
    }

    @Override protected String getPageTitle() { return "Browse & Reserve Equipment"; }

    private HBox buildContent() {
        HBox root = new HBox(0);
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // ── Left: equipment catalogue ──────────────────────────────────────────
        VBox catalogue = buildCatalogue();
        HBox.setHgrow(catalogue, Priority.ALWAYS);

        // ── Right: reservation panel ───────────────────────────────────────────
        VBox reservePanel = buildReservationPanel();
        reservePanel.setPrefWidth(320);
        reservePanel.setMinWidth(280);

        root.getChildren().addAll(catalogue, reservePanel);
        return root;
    }

    private VBox buildCatalogue() {
        VBox box = new VBox(20);
        box.setPadding(new Insets(28, 24, 28, 32));
        box.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        // Header
        VBox header = new VBox(4,
                UIHelper.pageTitle("Equipment Catalogue"),
                UIHelper.pageSubtitle("Select items to add to your reservation"));
        box.getChildren().add(header);

        // Filter bar
        HBox filterBar = buildFilterBar();
        box.getChildren().add(filterBar);

        // Equipment grid (scrollable)
        equipmentGrid = new VBox(12);
        ScrollPane scroll = new ScrollPane(equipmentGrid);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);
        box.getChildren().add(scroll);

        loadEquipment(null);
        return box;
    }

    private HBox buildFilterBar() {
        ComboBox<String> typeFilter = new ComboBox<>();
        typeFilter.getItems().addAll("All Types", "DRONE", "CAMERA", "LENS", "GIMBAL", "BATTERY", "ACCESSORY");
        typeFilter.setValue("All Types");
        typeFilter.setPrefWidth(160);

        TextField searchField = new TextField();
        searchField.setPromptText("Search equipment...");
        searchField.setPrefWidth(220);

        Button searchBtn = UIHelper.secondaryBtn("Search");
        searchBtn.setOnAction(e -> {
            String type = typeFilter.getValue().equals("All Types") ? null : typeFilter.getValue();
            String q = searchField.getText().toLowerCase().trim();
            filterEquipment(type, q);
        });

        typeFilter.setOnAction(e -> searchBtn.fire());

        HBox bar = new HBox(10, searchField, typeFilter, searchBtn);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void loadEquipment(String filterType) {
        equipmentGrid.getChildren().clear();
        try {
            allEquipment = filterType == null
                    ? reservationService.getAllEquipment()
                    : reservationService.getAllEquipment().stream()
                    .filter(e -> e.getType().name().equals(filterType))
                    .collect(java.util.stream.Collectors.toList());
            renderEquipmentCards();
        } catch (Exception e) {
            equipmentGrid.getChildren().add(UIHelper.errorAlert("Error: " + e.getMessage()));
        }
    }

    private void filterEquipment(String type, String query) {
        equipmentGrid.getChildren().clear();
        try {
            allEquipment = reservationService.getAllEquipment().stream()
                    .filter(e -> (type == null || e.getType().name().equals(type)))
                    .filter(e -> query.isEmpty() || e.getName().toLowerCase().contains(query))
                    .collect(java.util.stream.Collectors.toList());
            renderEquipmentCards();
        } catch (Exception e) {
            equipmentGrid.getChildren().add(UIHelper.errorAlert("Error: " + e.getMessage()));
        }
    }

    private void renderEquipmentCards() {
        for (EquipmentItem item : allEquipment) {
            equipmentGrid.getChildren().add(buildEquipmentCard(item));
        }
        if (allEquipment.isEmpty()) {
            equipmentGrid.getChildren().add(UIHelper.infoAlert("No equipment found matching your criteria."));
        }
    }

    private HBox buildEquipmentCard(EquipmentItem item) {
        boolean isSelected = selectedItemIds.contains(item.getItemId());
        boolean available  = item.getStatus() == EquipmentItem.ItemStatus.AVAILABLE;

        HBox card = new HBox(16);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setStyle(isSelected ? """
            -fx-background-color: #F5A62315;
            -fx-border-color: #F5A623;
            -fx-border-width: 1.5;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 16 20;
            """ : """
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 16 20;
            """);

        // Type icon
        String icon = switch(item.getType()) {
            case DRONE -> "🚁"; case CAMERA -> "📷"; case LENS -> "🔭";
            case GIMBAL -> "🎬"; default -> "🔧";
        };
        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 28px;");

        // Info
        VBox info = new VBox(4);
        Label name = new Label(item.getName());
        name.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label serialLabel = new Label("S/N: " + item.getSerialNumber() + "  |  " + item.getType());
        serialLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #8891A8;");
        Label desc = new Label(item.getDescription() != null ? item.getDescription() : "");
        desc.setStyle("-fx-font-size: 11px; -fx-text-fill: #555D72;");
        desc.setWrapText(true);
        info.getChildren().addAll(name, serialLabel, desc);
        HBox.setHgrow(info, Priority.ALWAYS);

        // Health & status
        VBox rightInfo = new VBox(6);
        rightInfo.setAlignment(Pos.CENTER_RIGHT);
        rightInfo.setMinWidth(140);

        VBox health = UIHelper.healthBar(item.getHealthScore());
        health.setAlignment(Pos.CENTER_RIGHT);

        Label statusBadge = UIHelper.statusBadge(item.getStatus().name().replace("_", " "));

        String pricePerDay = String.format("$%.0f/day",
                item.getMarketValue() != null ? item.getMarketValue().doubleValue() / 20.0 : 0);
        Label price = new Label(pricePerDay);
        price.setStyle("-fx-text-fill: #F5A623; -fx-font-weight: bold; -fx-font-size: 14px;");

        rightInfo.getChildren().addAll(price, health, statusBadge);

        // Select button
        Button selectBtn = isSelected
                ? UIHelper.dangerBtn("✓ Remove")
                : UIHelper.secondaryBtn("+ Select");
        selectBtn.getStyleClass().add("btn-small");
        selectBtn.setDisable(!available && !isSelected);

        selectBtn.setOnAction(e -> {
            if (isSelected) selectedItemIds.remove(item.getItemId());
            else selectedItemIds.add(item.getItemId());
            refreshEquipmentGrid();
            updateCostEstimate();
        });

        card.getChildren().addAll(iconLabel, info, rightInfo, selectBtn);

        // Dim unavailable items
        if (!available) card.setOpacity(0.55);
        return card;
    }

    private void refreshEquipmentGrid() {
        equipmentGrid.getChildren().clear();
        for (EquipmentItem item : allEquipment)
            equipmentGrid.getChildren().add(buildEquipmentCard(item));
    }

    private VBox buildReservationPanel() {
        VBox panel = new VBox(16);
        panel.setStyle("""
            -fx-background-color: #0A0C10;
            -fx-border-color: transparent transparent transparent #1E2330;
            -fx-border-width: 1;
            """);
        panel.setPadding(new Insets(28, 24, 28, 24));

        Label title = UIHelper.sectionTitle("Your Reservation");
        panel.getChildren().addAll(title, UIHelper.divider());

        // Dates
        startPicker = new DatePicker(LocalDate.now().plusDays(1));
        startPicker.setMaxWidth(Double.MAX_VALUE);
        endPicker = new DatePicker(LocalDate.now().plusDays(2));
        endPicker.setMaxWidth(Double.MAX_VALUE);

        startPicker.setOnAction(e -> updateCostEstimate());
        endPicker.setOnAction(e -> updateCostEstimate());

        panel.getChildren().addAll(
                UIHelper.labeledField("Start Date", startPicker),
                UIHelper.labeledField("End Date", endPicker));

        // Selected items summary
        panel.getChildren().add(UIHelper.divider());
        Label selTitle = UIHelper.mutedLabel("SELECTED ITEMS");
        panel.getChildren().add(selTitle);

        VBox selectedList = new VBox(6);
        panel.getChildren().add(selectedList);

        // Cost estimate
        panel.getChildren().add(UIHelper.divider());
        totalCostLabel = new Label("Total: $0.00");
        totalCostLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #F5A623;");
        Label depositLabel = new Label("Deposit (30%): $0.00");
        depositLabel.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 12px;");

        panel.getChildren().addAll(totalCostLabel, depositLabel);

        // Message
        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(Double.MAX_VALUE);
        messageLabel.setVisible(false);
        panel.getChildren().add(messageLabel);

        // Confirm button
        Button confirmBtn = UIHelper.primaryBtn("Confirm Reservation");
        confirmBtn.setMaxWidth(Double.MAX_VALUE);
        confirmBtn.setPrefHeight(44);
        confirmBtn.setOnAction(e -> handleConfirmReservation());
        panel.getChildren().add(confirmBtn);

        // Selected items update listener callback wired here
        updateSelectedList(selectedList, depositLabel);

        return panel;
    }

    private void updateSelectedList(VBox selectedList, Label depositLabel) {
        // We rebuild this each time — wire up via a refresh
        selectedList.getChildren().clear();
        if (selectedItemIds.isEmpty()) {
            Label empty = UIHelper.mutedLabel("No items selected yet");
            selectedList.getChildren().add(empty);
        } else {
            for (String id : selectedItemIds) {
                allEquipment.stream()
                        .filter(e -> e.getItemId().equals(id))
                        .findFirst().ifPresent(item -> {
                            Label l = new Label("• " + item.getName());
                            l.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 12px;");
                            selectedList.getChildren().add(l);
                        });
            }
        }
        updateCostEstimate();
    }

    private void updateCostEstimate() {
        if (startPicker == null || endPicker == null) return;
        LocalDate start = startPicker.getValue();
        LocalDate end   = endPicker.getValue();
        if (start == null || end == null || !end.isAfter(start)) {
            totalCostLabel.setText("Total: $0.00");
            return;
        }
        long days = start.until(end, java.time.temporal.ChronoUnit.DAYS);
        double total = 0;
        for (String id : selectedItemIds) {
            for (EquipmentItem item : allEquipment) {
                if (item.getItemId().equals(id) && item.getMarketValue() != null) {
                    total += (item.getMarketValue().doubleValue() / 20.0) * days;
                }
            }
        }
        totalCostLabel.setText(String.format("Total: $%.2f", total));
    }

    private void handleConfirmReservation() {
        if (selectedItemIds.isEmpty()) {
            showMsg("Please select at least one item.", false); return;
        }
        LocalDate sd = startPicker.getValue();
        LocalDate ed = endPicker.getValue();
        if (sd == null || ed == null) {
            showMsg("Please select start and end dates.", false); return;
        }

        String customerId = SessionManager.getInstance().getCurrentUserId();
        ServiceResult<RentalAgreement> result = reservationService.createReservation(
                customerId,
                new ArrayList<>(selectedItemIds),
                sd.atTime(9, 0),
                ed.atTime(17, 0));

        if (result.isSuccess()) {
            showMsg(result.getMessage(), true);
            selectedItemIds.clear();
            refreshEquipmentGrid();
        } else {
            showMsg(result.getMessage(), false);
        }
    }

    private void showMsg(String text, boolean ok) {
        messageLabel.setText(text);
        messageLabel.setStyle(ok
                ? "-fx-text-fill: #2ECC71; -fx-background-color: #2ECC7115; -fx-border-color: #2ECC7140; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 10; -fx-font-size: 12px;"
                : "-fx-text-fill: #E74C3C; -fx-background-color: #E74C3C15; -fx-border-color: #E74C3C40; " +
                "-fx-border-radius: 6; -fx-background-radius: 6; -fx-padding: 8 10; -fx-font-size: 12px;");
        messageLabel.setVisible(true);
    }
}