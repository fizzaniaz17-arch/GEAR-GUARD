package com.gearguard.ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;
import javafx.util.Duration;

/**
 * Factory methods for common UI components with GearGuard styling.
 */
public class UIHelper {

    private UIHelper() {}

    // ── Labels ────────────────────────────────────────────────────────────────

    public static Label pageTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("page-title");
        return l;
    }

    public static Label pageSubtitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("page-subtitle");
        return l;
    }

    public static Label sectionTitle(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("section-title");
        return l;
    }

    public static Label mutedLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("label-muted");
        return l;
    }

    public static Label valueLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("label-value");
        return l;
    }

    public static Label accentLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("accent-text");
        return l;
    }

    public static Label fieldLabel(String text) {
        Label l = new Label(text.toUpperCase());
        l.getStyleClass().add("field-label");
        return l;
    }

    // ── Buttons ───────────────────────────────────────────────────────────────

    public static Button primaryBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-primary");
        return b;
    }

    public static Button secondaryBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-secondary");
        return b;
    }

    public static Button dangerBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-danger");
        return b;
    }

    public static Button successBtn(String text) {
        Button b = new Button(text);
        b.getStyleClass().add("btn-success");
        return b;
    }

    // ── Inputs ────────────────────────────────────────────────────────────────

    public static VBox labeledField(String label, TextField field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    public static VBox labeledField(String label, PasswordField field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    public static VBox labeledField(String label, ComboBox<?> field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    public static VBox labeledField(String label, TextArea field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    public static VBox labeledField(String label, DatePicker field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    public static VBox labeledField(String label, HBox field) {
        VBox box = new VBox(4, fieldLabel(label), field);
        return box;
    }

    // ── Status badges ─────────────────────────────────────────────────────────

    public static Label statusBadge(String text) {
        Label l = new Label(text);
        String lower = text.toLowerCase();
        if (lower.contains("available") || lower.contains("confirmed") ||
                lower.contains("active") || lower.contains("paid") || lower.contains("closed"))
            l.getStyleClass().add("badge-green");
        else if (lower.contains("pending") || lower.contains("inspection") ||
                lower.contains("review") || lower.contains("reserved"))
            l.getStyleClass().add("badge-amber");
        else if (lower.contains("damage") || lower.contains("penalty") ||
                lower.contains("retired") || lower.contains("maintenance") ||
                lower.contains("suspended") || lower.contains("fail"))
            l.getStyleClass().add("badge-red");
        else if (lower.contains("dispute") || lower.contains("hold") ||
                lower.contains("use") || lower.contains("draft"))
            l.getStyleClass().add("badge-blue");
        else
            l.getStyleClass().add("badge-grey");
        return l;
    }

    // ── Cards ─────────────────────────────────────────────────────────────────

    public static VBox card(javafx.scene.Node... children) {
        VBox card = new VBox(12);
        card.getStyleClass().add("card");
        card.getChildren().addAll(children);
        return card;
    }

    public static HBox statCard(String value, String label, String color) {
        Label val = new Label(value);
        val.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: " + color + ";");
        Label lbl = new Label(label);
        lbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #8891A8;");
        VBox content = new VBox(4, val, lbl);
        HBox box = new HBox(content);
        box.getStyleClass().add("stat-card");
        HBox.setHgrow(content, Priority.ALWAYS);
        return box;
    }

    // ── Alert strips ──────────────────────────────────────────────────────────

    public static Label successAlert(String text) {
        Label l = new Label("✓  " + text);
        l.getStyleClass().add("alert-success");
        l.setMaxWidth(Double.MAX_VALUE);
        l.setWrapText(true);
        return l;
    }

    public static Label errorAlert(String text) {
        Label l = new Label("✕  " + text);
        l.getStyleClass().add("alert-error");
        l.setMaxWidth(Double.MAX_VALUE);
        l.setWrapText(true);
        return l;
    }

    public static Label infoAlert(String text) {
        Label l = new Label("ℹ  " + text);
        l.getStyleClass().add("alert-info");
        l.setMaxWidth(Double.MAX_VALUE);
        l.setWrapText(true);
        return l;
    }

    // ── Health score bar ──────────────────────────────────────────────────────

    public static VBox healthBar(int score) {
        ProgressBar bar = new ProgressBar(score / 100.0);
        bar.setPrefWidth(120);
        bar.setPrefHeight(6);
        if (score >= 70) bar.getStyleClass().add("green");
        else if (score < 40) bar.getStyleClass().add("red");
        Label scoreLabel = new Label(score + "/100");
        scoreLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: " +
                (score >= 70 ? GearGuardStyles.SUCCESS : score < 40 ? GearGuardStyles.ERROR : GearGuardStyles.WARNING) + ";");
        VBox box = new VBox(3, bar, scoreLabel);
        return box;
    }

    // ── Divider ───────────────────────────────────────────────────────────────

    public static Region divider() {
        Region r = new Region();
        r.getStyleClass().add("divider");
        r.setMaxWidth(Double.MAX_VALUE);
        VBox.setVgrow(r, Priority.NEVER);
        return r;
    }

    // ── Spacer ────────────────────────────────────────────────────────────────

    public static Region hSpacer() {
        Region r = new Region();
        HBox.setHgrow(r, Priority.ALWAYS);
        return r;
    }

    public static Region vSpacer() {
        Region r = new Region();
        VBox.setVgrow(r, Priority.ALWAYS);
        return r;
    }

    // ── Fade-in animation ─────────────────────────────────────────────────────

    public static void fadeIn(javafx.scene.Node node) {
        FadeTransition ft = new FadeTransition(Duration.millis(280), node);
        ft.setFromValue(0.0);
        ft.setToValue(1.0);
        ft.play();
    }

    // ── Side notification (temporary label that fades) ────────────────────────

    public static void showTempMessage(VBox container, String message, boolean success) {
        Label alert = success ? successAlert(message) : errorAlert(message);
        alert.setOpacity(0);
        container.getChildren().add(0, alert);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), alert);
        fadeIn.setToValue(1.0);
        fadeIn.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), alert);
            fadeOut.setDelay(Duration.seconds(3));
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(ev -> container.getChildren().remove(alert));
            fadeOut.play();
        });
        fadeIn.play();
    }

    // ── Dot indicator ────────────────────────────────────────────────────────

    public static Circle dot(String color) {
        Circle c = new Circle(5, Color.web(color));
        return c;
    }
}