package com.gearguard.ui;

/**
 * Central CSS stylesheet for the GearGuard dark professional UI.
 * Design: Dark slate/charcoal with amber accent, Monserrat-style bold headings.
 * All inline CSS is kept here for maintainability.
 */
public class GearGuardStyles {

    // ── Color palette ─────────────────────────────────────────────────────────
    public static final String BG_DARKEST   = "#0D0F14";
    public static final String BG_DARK      = "#13161E";
    public static final String BG_CARD      = "#1A1E2A";
    public static final String BG_CARD_ALT  = "#1F2433";
    public static final String BG_HOVER     = "#252B3B";
    public static final String ACCENT       = "#F5A623";   // amber
    public static final String ACCENT_DARK  = "#C47D0E";
    public static final String ACCENT_LIGHT = "#FFD080";
    public static final String TEXT_PRIMARY  = "#F0F2F8";
    public static final String TEXT_SECONDARY= "#8891A8";
    public static final String TEXT_MUTED    = "#555D72";
    public static final String SUCCESS      = "#2ECC71";
    public static final String ERROR        = "#E74C3C";
    public static final String WARNING      = "#F39C12";
    public static final String INFO         = "#3498DB";
    public static final String BORDER       = "#2A2F3E";
    public static final String BORDER_ACCENT= "#F5A62340";

    // ── Full application CSS ──────────────────────────────────────────────────
    public static final String MAIN_CSS = """
        .root {
            -fx-background-color: #0D0F14;
            -fx-font-family: 'Segoe UI', 'Helvetica Neue', Arial, sans-serif;
            -fx-font-size: 13px;
        }

        /* ── Sidebar ─────────────────────────────────────────────────────── */
        .sidebar {
            -fx-background-color: #0A0C10;
            -fx-border-color: #1E2330;
            -fx-border-width: 0 1 0 0;
        }
        .sidebar-logo {
            -fx-font-size: 22px;
            -fx-font-weight: bold;
            -fx-text-fill: #F5A623;
            -fx-padding: 0 0 0 4;
        }
        .sidebar-logo-sub {
            -fx-font-size: 10px;
            -fx-text-fill: #555D72;
            -fx-padding: 0 0 0 2;
        }
        .sidebar-section-label {
            -fx-text-fill: #444D60;
            -fx-font-size: 10px;
            -fx-font-weight: bold;
            -fx-padding: 12 0 4 16;
        }
        .nav-btn {
            -fx-background-color: transparent;
            -fx-text-fill: #8891A8;
            -fx-font-size: 13px;
            -fx-alignment: CENTER_LEFT;
            -fx-padding: 10 16 10 16;
            -fx-cursor: hand;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-pref-width: 200;
            -fx-graphic-text-gap: 10;
        }
        .nav-btn:hover {
            -fx-background-color: #1A1E2A;
            -fx-text-fill: #F0F2F8;
        }
        .nav-btn-active {
            -fx-background-color: #F5A62318;
            -fx-text-fill: #F5A623;
            -fx-border-color: #F5A62340;
            -fx-border-width: 0 0 0 3;
            -fx-border-radius: 0 8 8 0;
            -fx-background-radius: 0 8 8 0;
        }

        /* ── Cards ───────────────────────────────────────────────────────── */
        .card {
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 12;
            -fx-background-radius: 12;
            -fx-padding: 24;
            -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 12, 0, 0, 4);
        }
        .card:hover {
            -fx-border-color: #F5A62340;
            -fx-effect: dropshadow(gaussian, rgba(245,166,35,0.12), 20, 0, 0, 6);
        }
        .stat-card {
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 12;
            -fx-background-radius: 12;
            -fx-padding: 20;
        }

        /* ── Headings ────────────────────────────────────────────────────── */
        .page-title {
            -fx-font-size: 26px;
            -fx-font-weight: bold;
            -fx-text-fill: #F0F2F8;
        }
        .page-subtitle {
            -fx-font-size: 13px;
            -fx-text-fill: #8891A8;
        }
        .section-title {
            -fx-font-size: 16px;
            -fx-font-weight: bold;
            -fx-text-fill: #F0F2F8;
        }
        .label-muted {
            -fx-text-fill: #8891A8;
            -fx-font-size: 12px;
        }
        .label-value {
            -fx-text-fill: #F0F2F8;
            -fx-font-size: 13px;
        }
        .accent-text {
            -fx-text-fill: #F5A623;
            -fx-font-weight: bold;
        }

        /* ── Buttons ─────────────────────────────────────────────────────── */
        .btn-primary {
            -fx-background-color: #F5A623;
            -fx-text-fill: #0D0F14;
            -fx-font-weight: bold;
            -fx-font-size: 13px;
            -fx-padding: 11 24 11 24;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            -fx-effect: dropshadow(gaussian, rgba(245,166,35,0.35), 12, 0, 0, 4);
        }
        .btn-primary:hover {
            -fx-background-color: #FFD080;
            -fx-effect: dropshadow(gaussian, rgba(245,166,35,0.55), 18, 0, 0, 6);
        }
        .btn-primary:pressed {
            -fx-background-color: #C47D0E;
        }
        .btn-secondary {
            -fx-background-color: transparent;
            -fx-text-fill: #F5A623;
            -fx-font-size: 13px;
            -fx-padding: 10 22 10 22;
            -fx-border-color: #F5A62360;
            -fx-border-width: 1;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        }
        .btn-secondary:hover {
            -fx-background-color: #F5A62315;
            -fx-border-color: #F5A623;
        }
        .btn-danger {
            -fx-background-color: #E74C3C22;
            -fx-text-fill: #E74C3C;
            -fx-font-size: 13px;
            -fx-padding: 10 22 10 22;
            -fx-border-color: #E74C3C50;
            -fx-border-width: 1;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        }
        .btn-danger:hover {
            -fx-background-color: #E74C3C33;
        }
        .btn-success {
            -fx-background-color: #2ECC7122;
            -fx-text-fill: #2ECC71;
            -fx-font-size: 13px;
            -fx-padding: 10 22 10 22;
            -fx-border-color: #2ECC7150;
            -fx-border-width: 1;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-cursor: hand;
        }
        .btn-success:hover { -fx-background-color: #2ECC7133; }
        .btn-small {
            -fx-font-size: 11px;
            -fx-padding: 5 12 5 12;
            -fx-border-radius: 6;
            -fx-background-radius: 6;
        }

        /* ── Inputs ──────────────────────────────────────────────────────── */
        .text-field, .password-field, .text-area, .combo-box, .date-picker {
            -fx-background-color: #0D0F14;
            -fx-border-color: #2A2F3E;
            -fx-border-width: 1;
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-text-fill: #F0F2F8;
            -fx-prompt-text-fill: #555D72;
            -fx-padding: 10 14 10 14;
            -fx-font-size: 13px;
        }
        .text-field:focused, .password-field:focused,
        .text-area:focused, .date-picker:focused {
            -fx-border-color: #F5A623;
            -fx-effect: dropshadow(gaussian, rgba(245,166,35,0.2), 8, 0, 0, 0);
        }
        .text-area {
            -fx-pref-row-count: 4;
        }
        .combo-box .list-cell {
            -fx-text-fill: #F0F2F8;
            -fx-background-color: #1A1E2A;
        }
        .combo-box-popup .list-view {
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
        }
        .combo-box-popup .list-view .list-cell:hover {
            -fx-background-color: #252B3B;
        }
        .field-label {
            -fx-text-fill: #8891A8;
            -fx-font-size: 12px;
            -fx-font-weight: bold;
            -fx-padding: 0 0 4 0;
        }

        /* ── Tables ──────────────────────────────────────────────────────── */
        .table-view {
            -fx-background-color: #1A1E2A;
            -fx-border-color: #2A2F3E;
            -fx-border-radius: 10;
            -fx-background-radius: 10;
        }
        .table-view .column-header-background {
            -fx-background-color: #13161E;
        }
        .table-view .column-header, .table-view .filler {
            -fx-background-color: transparent;
            -fx-border-color: transparent transparent #2A2F3E transparent;
        }
        .table-view .column-header .label {
            -fx-text-fill: #8891A8;
            -fx-font-weight: bold;
            -fx-font-size: 11px;
            -fx-padding: 12 8 12 8;
        }
        .table-row-cell {
            -fx-background-color: transparent;
            -fx-border-color: transparent transparent #1E2330 transparent;
            -fx-text-fill: #F0F2F8;
        }
        .table-row-cell:hover {
            -fx-background-color: #252B3B;
        }
        .table-row-cell:selected {
            -fx-background-color: #F5A62318;
        }
        .table-row-cell .table-cell {
            -fx-text-fill: #F0F2F8;
            -fx-padding: 10 8;
            -fx-font-size: 12px;
        }
        .table-view .scroll-bar:vertical,
        .table-view .scroll-bar:horizontal {
            -fx-background-color: transparent;
        }

        /* ── Badges / Status chips ────────────────────────────────────────── */
        .badge-green  { -fx-background-color: #2ECC7122; -fx-text-fill: #2ECC71; -fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; }
        .badge-amber  { -fx-background-color: #F5A62322; -fx-text-fill: #F5A623; -fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; }
        .badge-red    { -fx-background-color: #E74C3C22; -fx-text-fill: #E74C3C; -fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; }
        .badge-blue   { -fx-background-color: #3498DB22; -fx-text-fill: #3498DB; -fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; }
        .badge-grey   { -fx-background-color: #2A2F3E;   -fx-text-fill: #8891A8; -fx-background-radius: 20; -fx-padding: 3 10; -fx-font-size: 11px; -fx-font-weight: bold; }

        /* ── Health bar ──────────────────────────────────────────────────── */
        .progress-bar {
            -fx-background-color: #0D0F14;
            -fx-border-radius: 4;
            -fx-background-radius: 4;
        }
        .progress-bar .bar {
            -fx-background-color: #F5A623;
            -fx-background-radius: 4;
        }
        .progress-bar.green .bar { -fx-background-color: #2ECC71; }
        .progress-bar.red   .bar { -fx-background-color: #E74C3C; }

        /* ── Scroll pane ─────────────────────────────────────────────────── */
        .scroll-pane {
            -fx-background-color: transparent;
            -fx-border-color: transparent;
        }
        .scroll-pane .viewport { -fx-background-color: transparent; }
        .scroll-bar:vertical   { -fx-background-color: transparent; -fx-pref-width: 6; }
        .scroll-bar:horizontal { -fx-background-color: transparent; -fx-pref-height: 6; }
        .scroll-bar .thumb     { -fx-background-color: #2A2F3E; -fx-background-radius: 3; }
        .scroll-bar .increment-button,
        .scroll-bar .decrement-button { -fx-background-color: transparent; -fx-padding: 0; }

        /* ── Separator ───────────────────────────────────────────────────── */
        .separator .line { -fx-stroke: #2A2F3E; -fx-border-color: #2A2F3E; }

        /* ── Alert / notification strip ──────────────────────────────────── */
        .alert-success {
            -fx-background-color: #2ECC7115;
            -fx-border-color: #2ECC7140;
            -fx-border-radius: 8; -fx-background-radius: 8;
            -fx-padding: 10 16; -fx-text-fill: #2ECC71;
        }
        .alert-error {
            -fx-background-color: #E74C3C15;
            -fx-border-color: #E74C3C40;
            -fx-border-radius: 8; -fx-background-radius: 8;
            -fx-padding: 10 16; -fx-text-fill: #E74C3C;
        }
        .alert-info {
            -fx-background-color: #3498DB15;
            -fx-border-color: #3498DB40;
            -fx-border-radius: 8; -fx-background-radius: 8;
            -fx-padding: 10 16; -fx-text-fill: #3498DB;
        }

        /* ── Divider line ────────────────────────────────────────────────── */
        .divider { -fx-background-color: #2A2F3E; -fx-pref-height: 1; }

        /* ── Check box ───────────────────────────────────────────────────── */
        .check-box { -fx-text-fill: #F0F2F8; }
        .check-box .box { -fx-background-color: #0D0F14; -fx-border-color: #2A2F3E; -fx-border-radius: 4; -fx-background-radius: 4; }
        .check-box:selected .box { -fx-background-color: #F5A623; -fx-border-color: #F5A623; }
        .check-box:selected .mark { -fx-background-color: #0D0F14; }

        /* ── Radio button ─────────────────────────────────────────────────── */
        .radio-button { -fx-text-fill: #F0F2F8; }
        .radio-button .radio { -fx-border-color: #2A2F3E; -fx-background-color: #0D0F14; }
        .radio-button:selected .radio { -fx-border-color: #F5A623; }
        .radio-button:selected .dot { -fx-background-color: #F5A623; }

        /* ── Spinner ─────────────────────────────────────────────────────── */
        .spinner { -fx-background-color: #0D0F14; -fx-border-color: #2A2F3E; -fx-border-radius: 8; }
        .spinner .text-field { -fx-border-color: transparent; }

        /* ── Tooltip ─────────────────────────────────────────────────────── */
        .tooltip { -fx-background-color: #13161E; -fx-text-fill: #F0F2F8; -fx-border-color: #2A2F3E; -fx-border-radius: 6; -fx-font-size: 12px; }
    """;

    // ── Helper: inline CSS for specific elements ──────────────────────────────

    public static String panelBg(String color) {
        return "-fx-background-color: " + color + ";";
    }

    public static String textStyle(String color, int size, boolean bold) {
        return "-fx-text-fill: " + color + "; -fx-font-size: " + size + "px;" +
                (bold ? " -fx-font-weight: bold;" : "");
    }
}