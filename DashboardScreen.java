package com.gearguard.ui.screens;

import com.gearguard.model.*;
import com.gearguard.service.*;
import com.gearguard.ui.GearGuardStyles;
import com.gearguard.ui.NavigationManager;
import com.gearguard.ui.UIHelper;
import com.gearguard.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

import java.util.List;

/**
 * Main Dashboard screen shown after login.
 */
public class DashboardScreen extends BaseLayout {

    private ReservationService reservationService;
    private InspectionService  inspectionService;
    private DisputeService     disputeService;

    public DashboardScreen() {
        activeNav = "dashboard";
        try {
            reservationService = new ReservationService();
            inspectionService  = new InspectionService();
            disputeService     = new DisputeService();
        } catch (Exception e) { e.printStackTrace(); }
    }

    public Scene build() {
        try {
            ScrollPane scroll = new ScrollPane(buildContent());
            scroll.setFitToWidth(true);
            scroll.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
            Scene scene = buildScene(scroll);
            UIHelper.fadeIn(scroll);
            return scene;
        } catch (Exception e) {
            e.printStackTrace();
            // Fallback scene showing the error
            Label err = new Label("Dashboard error: " + e.getMessage());
            err.setStyle("-fx-text-fill: red; -fx-font-size: 14px; -fx-padding: 40;");
            err.setWrapText(true);
            return new Scene(new VBox(err), 800, 600);
        }
    }

    @Override protected String getPageTitle() { return "Dashboard"; }

    private VBox buildContent() {
        VBox root = new VBox(28);
        root.setPadding(new Insets(32, 36, 32, 36));
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");

        SessionManager session = SessionManager.getInstance();
        boolean isCustomer = session.isCustomer();

        // ── Welcome banner ────────────────────────────────────────────────────
        HBox welcomeBanner = buildWelcomeBanner(session.getCurrentUserName(),
                isCustomer ? "Customer" : session.getCurrentStaff().getRole().name().replace("_"," "));
        root.getChildren().add(welcomeBanner);

        // ── Stat cards row ────────────────────────────────────────────────────
        HBox statsRow = buildStatsRow(isCustomer, session);
        root.getChildren().add(statsRow);

        // ── Quick actions + recent activity ───────────────────────────────────
        HBox mainRow = new HBox(24);
        mainRow.setAlignment(Pos.TOP_LEFT);
        VBox quickActions = buildQuickActions(isCustomer);
        VBox recentActivity = buildRecentActivity(session);
        HBox.setHgrow(recentActivity, Priority.ALWAYS);
        mainRow.getChildren().addAll(quickActions, recentActivity);
        root.getChildren().add(mainRow);

        // ── Equipment status overview ─────────────────────────────────────────
        root.getChildren().add(buildEquipmentOverview());

        return root;
    }

    private HBox buildWelcomeBanner(String name, String role) {
        HBox banner = new HBox();
        banner.setStyle("""
            -fx-background-color: linear-gradient(to right, #1A1E2A, #13161E);
            -fx-border-color: #F5A62330;
            -fx-border-width: 1;
            -fx-border-radius: 16;
            -fx-background-radius: 16;
            -fx-padding: 28 32;
            """);
        banner.setAlignment(Pos.CENTER_LEFT);
        banner.setSpacing(20);

        Circle avatar = new Circle(32, Color.web(GearGuardStyles.ACCENT, 0.15));
        Label initial = new Label(name.substring(0, 1).toUpperCase());
        initial.setStyle("-fx-text-fill: #F5A623; -fx-font-size: 22px; -fx-font-weight: bold;");
        StackPane avatarStack = new StackPane(avatar, initial);

        VBox textBox = new VBox(4);
        Label greeting = new Label("Welcome back, " + name.split(" ")[0] + " 👋");
        greeting.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");
        Label subGreet = new Label("You're signed in as " + role + " — GearGuard is ready.");
        subGreet.setStyle("-fx-font-size: 13px; -fx-text-fill: #8891A8;");
        textBox.getChildren().addAll(greeting, subGreet);

        Region spacer = UIHelper.hSpacer();

        // Live date
        Label dateLabel = new Label(java.time.LocalDate.now().toString());
        dateLabel.setStyle("-fx-text-fill: #F5A623; -fx-font-size: 14px; -fx-font-weight: bold;");

        banner.getChildren().addAll(avatarStack, textBox, spacer, dateLabel);
        return banner;
    }

    private HBox buildStatsRow(boolean isCustomer, SessionManager session) {
        HBox row = new HBox(16);
        row.setAlignment(Pos.CENTER_LEFT);

        try {
            if (isCustomer) {
                List<RentalAgreement> agreements =
                        reservationService.getCustomerReservations(session.getCurrentUserId());
                long active = agreements.stream()
                        .filter(a -> a.getStatus() == RentalAgreement.AgreementStatus.IN_USE ||
                                a.getStatus() == RentalAgreement.AgreementStatus.CONFIRMED ||
                                a.getStatus() == RentalAgreement.AgreementStatus.PICKUP_READY)
                        .count();
                long total = agreements.size();
                int trust = session.getCurrentCustomer().getTrustScore();
                List<DamagePenalty> penalties =
                        inspectionService.getPenaltiesForCustomer(session.getCurrentUserId());

                row.getChildren().addAll(
                        statCard(String.valueOf(active), "Active Rentals",    GearGuardStyles.ACCENT),
                        statCard(String.valueOf(total),  "Total Bookings",    GearGuardStyles.INFO),
                        statCard(trust + "%",            "Trust Score",       GearGuardStyles.SUCCESS),
                        statCard(String.valueOf(penalties.size()), "Penalties", GearGuardStyles.ERROR)
                );
            } else {
                List<RentalAgreement> all = reservationService.getAllReservations();
                List<EquipmentItem> equip = reservationService.getAllEquipment();
                long active = all.stream()
                        .filter(a -> a.getStatus() == RentalAgreement.AgreementStatus.IN_USE).count();
                long available = equip.stream()
                        .filter(e -> e.getStatus() == EquipmentItem.ItemStatus.AVAILABLE).count();
                List<DamageDispute> disputes = disputeService.getAllDisputes();

                row.getChildren().addAll(
                        statCard(String.valueOf(all.size()),      "Total Reservations",  GearGuardStyles.ACCENT),
                        statCard(String.valueOf(active),          "Currently On Rent",   GearGuardStyles.INFO),
                        statCard(String.valueOf(available),       "Available Equipment", GearGuardStyles.SUCCESS),
                        statCard(String.valueOf(disputes.size()), "Open Disputes",       GearGuardStyles.ERROR)
                );
            }
        } catch (Exception e) {
            row.getChildren().add(UIHelper.errorAlert("Could not load stats: " + e.getMessage()));
        }

        for (javafx.scene.Node n : row.getChildren()) HBox.setHgrow(n, Priority.ALWAYS);
        return row;
    }

    private HBox statCard(String value, String label, String color) {
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #8891A8;");
        VBox content = new VBox(4, val, lbl);
        HBox box = new HBox(content);
        box.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 22 24;
            """);
        return box;
    }

    private VBox buildQuickActions(boolean isCustomer) {
        VBox box = new VBox(12);
        box.setPrefWidth(260);
        box.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        Label title = UIHelper.sectionTitle("Quick Actions");
        box.getChildren().add(title);
        box.getChildren().add(UIHelper.divider());

        if (isCustomer) {
            Button b1 = UIHelper.primaryBtn("🔍  Browse Equipment");
            b1.setMaxWidth(Double.MAX_VALUE);
            b1.setOnAction(e -> NavigationManager.getInstance().showReserveEquipment());

            Button b2 = UIHelper.secondaryBtn("📋  My Reservations");
            b2.setMaxWidth(Double.MAX_VALUE);
            b2.setOnAction(e -> NavigationManager.getInstance().showMyReservations());

            Button b3 = UIHelper.secondaryBtn("⚖   Damage Disputes");
            b3.setMaxWidth(Double.MAX_VALUE);
            b3.setOnAction(e -> NavigationManager.getInstance().showDisputeList());

            box.getChildren().addAll(b1, b2, b3);
        } else {
            Button b1 = UIHelper.primaryBtn("🔬  Return Inspection");
            b1.setMaxWidth(Double.MAX_VALUE);
            b1.setOnAction(e -> NavigationManager.getInstance().showReturnInspection());

            Button b2 = UIHelper.secondaryBtn("📋  All Reservations");
            b2.setMaxWidth(Double.MAX_VALUE);
            b2.setOnAction(e -> NavigationManager.getInstance().showMyReservations());

            Button b3 = UIHelper.secondaryBtn("⚖   Manage Disputes");
            b3.setMaxWidth(Double.MAX_VALUE);
            b3.setOnAction(e -> NavigationManager.getInstance().showDisputeList());

            box.getChildren().addAll(b1, b2, b3);
        }
        return box;
    }

    private VBox buildRecentActivity(SessionManager session) {
        VBox box = new VBox(12);
        box.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        Label title = UIHelper.sectionTitle("Recent Activity");
        box.getChildren().addAll(title, UIHelper.divider());

        try {
            List<RentalAgreement> agreements = session.isCustomer()
                    ? reservationService.getCustomerReservations(session.getCurrentUserId())
                    : reservationService.getAllReservations();

            if (agreements.isEmpty()) {
                box.getChildren().add(UIHelper.mutedLabel("No recent activity to display."));
            } else {
                int count = 0;
                for (RentalAgreement ag : agreements) {
                    if (count++ >= 5) break;
                    box.getChildren().add(activityRow(ag));
                }
            }
        } catch (Exception e) {
            box.getChildren().add(UIHelper.errorAlert("Error loading activity."));
        }
        return box;
    }

    private HBox activityRow(RentalAgreement ag) {
        String status = ag.getStatus().name().replace("_", " ");
        Label statusBadge = UIHelper.statusBadge(status);

        Label idLabel = new Label(ag.getAgreementId());
        idLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #F0F2F8; -fx-font-weight: bold;");

        Label dateLabel = new Label(ag.getStartDate().toLocalDate() + " → " + ag.getEndDate().toLocalDate());
        dateLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #8891A8;");

        VBox info = new VBox(2, idLabel, dateLabel);
        HBox row = new HBox(12, info, UIHelper.hSpacer(), statusBadge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-padding: 8 0;");
        return row;
    }

    private VBox buildEquipmentOverview() {
        VBox box = new VBox(14);
        box.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 12; -fx-background-radius: 12;
            -fx-padding: 24;
            """);

        HBox header = new HBox(UIHelper.sectionTitle("Equipment Health Overview"), UIHelper.hSpacer());
        box.getChildren().addAll(header, UIHelper.divider());

        try {
            List<EquipmentItem> items = reservationService.getAllEquipment();
            javafx.scene.layout.FlowPane grid = new javafx.scene.layout.FlowPane(16, 12);
            grid.setPrefWrapLength(Double.MAX_VALUE);

            for (EquipmentItem item : items.subList(0, Math.min(6, items.size()))) {
                VBox card = buildEquipmentMiniCard(item);
                grid.getChildren().add(card);
            }
            box.getChildren().add(grid);
        } catch (Exception e) {
            box.getChildren().add(UIHelper.errorAlert("Error loading equipment."));
        }
        return box;
    }

    private VBox buildEquipmentMiniCard(EquipmentItem item) {
        VBox card = new VBox(8);
        card.setStyle("""
            -fx-background-color: #13161E;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 10; -fx-background-radius: 10;
            -fx-padding: 14 16;
            -fx-min-width: 160;
            """);

        Label name = new Label(item.getName().length() > 18
                ? item.getName().substring(0, 16) + "…" : item.getName());
        name.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #F0F2F8;");

        Label type = new Label(item.getType().name());
        type.setStyle("-fx-font-size: 10px; -fx-text-fill: #8891A8;");

        VBox healthBar = UIHelper.healthBar(item.getHealthScore());
        Label statusBadge = UIHelper.statusBadge(item.getStatus().name().replace("_", " "));

        card.getChildren().addAll(name, type, healthBar, statusBadge);
        return card;
    }
}