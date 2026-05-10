package com.gearguard.ui.screens;

import com.gearguard.ui.GearGuardStyles;
import com.gearguard.ui.NavigationManager;
import com.gearguard.ui.UIHelper;
import com.gearguard.util.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;

/**
 * Shared layout shell for all authenticated screens.
 * Contains sidebar navigation and topbar.
 */
public abstract class BaseLayout {

    protected String activeNav = "";

    /** Build the full scene wrapping the given content */
    public Scene buildScene(Node content) {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: " + GearGuardStyles.BG_DARKEST + ";");
        root.setLeft(buildSidebar());
        root.setTop(buildTopBar());
        root.setCenter(content);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(
                "data:text/css," + java.net.URLEncoder.encode(GearGuardStyles.MAIN_CSS,
                        java.nio.charset.StandardCharsets.UTF_8).replace("+", "%20"));
        UIHelper.fadeIn(root);
        return scene;
    }

    // ── Sidebar ───────────────────────────────────────────────────────────────
    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(0, 8, 20, 8));
        sidebar.setSpacing(2);

        // Logo section
        VBox logoBox = new VBox(2);
        logoBox.setPadding(new Insets(24, 12, 20, 12));
        Label logoTop = new Label("⬡ GearGuard");
        logoTop.getStyleClass().add("sidebar-logo");
        Label logoSub = new Label("Rental Management System");
        logoSub.getStyleClass().add("sidebar-logo-sub");
        logoBox.getChildren().addAll(logoTop, logoSub);

        Region topDivider = new Region();
        topDivider.setStyle("-fx-background-color: #1E2330;");
        topDivider.setPrefHeight(1);
        topDivider.setMaxWidth(Double.MAX_VALUE);

        sidebar.getChildren().addAll(logoBox, topDivider);

        SessionManager session = SessionManager.getInstance();
        boolean isCustomer = session.isCustomer();
        boolean isStaff    = session.isStaff();

        // MAIN section
        sidebar.getChildren().add(sectionLabel("MAIN"));
        sidebar.getChildren().add(navBtn("🏠", "Dashboard",    "dashboard", () ->
                NavigationManager.getInstance().showDashboard()));

        // CUSTOMER section
        if (isCustomer) {
            sidebar.getChildren().add(sectionLabel("CUSTOMER"));
            sidebar.getChildren().add(navBtn("🔍", "Browse Equipment", "reserve", () ->
                    NavigationManager.getInstance().showReserveEquipment()));
            sidebar.getChildren().add(navBtn("📋", "My Reservations", "reservations", () ->
                    NavigationManager.getInstance().showMyReservations()));
            sidebar.getChildren().add(navBtn("⚖", "Damage Disputes",  "disputes", () ->
                    NavigationManager.getInstance().showDisputeList()));
        }

        // STAFF section
        if (isStaff) {
            sidebar.getChildren().add(sectionLabel("STAFF"));
            sidebar.getChildren().add(navBtn("📋", "All Reservations", "reservations", () ->
                    NavigationManager.getInstance().showMyReservations()));
            sidebar.getChildren().add(navBtn("🔬", "Return Inspection", "inspection", () ->
                    NavigationManager.getInstance().showReturnInspection()));
            sidebar.getChildren().add(navBtn("⚖", "Manage Disputes",   "disputes", () ->
                    NavigationManager.getInstance().showDisputeList()));
        }

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Region bottomDivider = new Region();
        bottomDivider.setStyle("-fx-background-color: #1E2330;");
        bottomDivider.setPrefHeight(1);
        bottomDivider.setMaxWidth(Double.MAX_VALUE);

        Button logoutBtn = new Button("⬡  Sign Out");
        logoutBtn.getStyleClass().add("nav-btn");
        logoutBtn.setStyle("-fx-text-fill: #E74C3C;");
        logoutBtn.setOnAction(e -> {
            SessionManager.getInstance().logout();
            NavigationManager.getInstance().showLogin();
        });

        sidebar.getChildren().addAll(spacer, bottomDivider, logoutBtn);
        return sidebar;
    }

    private Label sectionLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("sidebar-section-label");
        return l;
    }

    private Button navBtn(String icon, String label, String navKey, Runnable action) {
        Button btn = new Button(icon + "   " + label);
        btn.getStyleClass().add("nav-btn");
        if (navKey.equals(activeNav)) btn.getStyleClass().add("nav-btn-active");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    // ── Topbar ────────────────────────────────────────────────────────────────
    private HBox buildTopBar() {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(14, 28, 14, 28));
        bar.setStyle("""
            -fx-background-color: #0D0F14;
            -fx-border-color: transparent transparent #1E2330 transparent;
            -fx-border-width: 1;
            """);
        bar.setSpacing(12);

        // Breadcrumb / page path
        Label breadcrumb = new Label(getPageTitle());
        breadcrumb.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 15px; -fx-font-weight: bold;");

        Region spacer = UIHelper.hSpacer();

        // User chip
        SessionManager session = SessionManager.getInstance();
        String name = session.getCurrentUserName();
        String role = session.isStaff() ?
                session.getCurrentStaff().getRole().name().replace("_", " ") : "Customer";

        Circle avatar = new Circle(18, Color.web(GearGuardStyles.ACCENT));
        Label avatarInitial = new Label(name.substring(0, 1).toUpperCase());
        avatarInitial.setStyle("-fx-text-fill: #0D0F14; -fx-font-weight: bold; -fx-font-size: 13px;");
        StackPane avatarStack = new StackPane(avatar, avatarInitial);

        VBox userInfo = new VBox(1);
        Label userName = new Label(name);
        userName.setStyle("-fx-text-fill: #F0F2F8; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label userRole = new Label(role);
        userRole.setStyle("-fx-text-fill: #8891A8; -fx-font-size: 11px;");
        userInfo.getChildren().addAll(userName, userRole);

        HBox userChip = new HBox(10, avatarStack, userInfo);
        userChip.setAlignment(Pos.CENTER_LEFT);
        userChip.setStyle("""
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 24; -fx-background-radius: 24;
            -fx-padding: 8 16;
            """);

        bar.getChildren().addAll(breadcrumb, spacer, userChip);
        return bar;
    }

    /** Override to set the page title shown in the topbar. */
    protected abstract String getPageTitle();
}