package com.nasigoreng71.pos.controller;

import com.nasigoreng71.pos.data.DataStore;
import com.nasigoreng71.pos.model.Transaction;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.ResourceBundle;

/**
 * Controller untuk Laporan.fxml
 * Dashboard penjualan: kartu statistik, bar chart menu terlaris,
 * breakdown metode pembayaran, filter periode.
 */
public class LaporanController implements Initializable {

    @FXML private Label           lblUpdateTime;
    @FXML private ComboBox<String> cbPeriode;
    @FXML private HBox            statsRow;
    @FXML private VBox            barChartBox;
    @FXML private VBox            metodePembayaranBox;

    // Referensi label nilai kartu supaya bisa diupdate saat periode berubah
    private Label lblOmzetValue;
    private Label lblOrderValue;
    private Label lblGrowthValue;
    private Label lblAvgValue;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy HH:mm",
                        new Locale("id", "ID")));
        lblUpdateTime.setText("Update terakhir: " + now);

        cbPeriode.getItems().addAll("Hari Ini", "Bulan Ini", "Tahun Ini");
        cbPeriode.setValue("Hari Ini");

        buildStatsCards();
        buildBarChart();
        buildMetodePembayaran();
    }

    // ── Navigasi Sidebar ────────────────────────────────────────────────────

    @FXML private void onKasir()   { navigateTo("/com/nasigoreng71/pos/Kasir.fxml"); }
    @FXML private void onManajemenMenu() { navigateTo("/com/nasigoreng71/pos/ManajemenMenu.fxml"); }
    @FXML private void onBahan()   { navigateTo("/com/nasigoreng71/pos/Bahan.fxml"); }
    @FXML private void onRiwayat() { navigateTo("/com/nasigoreng71/pos/Riwayat.fxml"); }
    @FXML private void onLaporan() { /* halaman ini */ }

    // ── Stat Cards ──────────────────────────────────────────────────────────

    private void buildStatsCards() {
        int totalRevenue = DataStore.TRANSACTIONS.stream().mapToInt(Transaction::getTotal).sum();
        int totalOrders  = DataStore.TRANSACTIONS.size();
        int avg          = totalOrders > 0 ? totalRevenue / totalOrders : 0;

        VBox card1 = buildStatCard("💰", "Omzet Hari Ini",
                DataStore.formatRupiah(totalRevenue), "#fee2e2", "#7f1d1d");
        lblOmzetValue = getValueLabel(card1);

        VBox card2 = buildStatCard("🛒", "Total Pesanan",
                String.valueOf(totalOrders), "#ffedd5", "#c2410c");
        lblOrderValue = getValueLabel(card2);

        VBox card3 = buildStatCard("📈", "Kenaikan", "+12%", "#dcfce7", "#14532d");
        lblGrowthValue = getValueLabel(card3);

        VBox card4 = buildStatCard("💳", "Rata-rata/Transaksi",
                DataStore.formatRupiah(avg), "#dbeafe", "#1d4ed8");
        lblAvgValue = getValueLabel(card4);

        statsRow.getChildren().setAll(card1, card2, card3, card4);
        for (VBox c : List.of(card1, card2, card3, card4)) HBox.setHgrow(c, Priority.ALWAYS);
    }

    private VBox buildStatCard(String emoji, String labelText, String valueText,
                               String bgColor, String fgColor) {
        VBox card = new VBox();
        card.getStyleClass().add("stat-card");
        card.setPadding(new Insets(16));

        HBox inner = new HBox(12);
        inner.setAlignment(Pos.CENTER_LEFT);

        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(44, 44);
        iconBox.setMinSize(44, 44);
        iconBox.setStyle("-fx-background-color:" + bgColor + "; -fx-background-radius:22;");
        Label emojiLbl = new Label(emoji);
        emojiLbl.setFont(Font.font(20));
        iconBox.getChildren().add(emojiLbl);

        VBox texts = new VBox(3);
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("card-value-label");
        Label val = new Label(valueText);
        val.setFont(Font.font("Segoe UI", FontWeight.BOLD, 18));
        val.setTextFill(Color.web(fgColor));
        texts.getChildren().addAll(lbl, val);

        inner.getChildren().addAll(iconBox, texts);
        card.getChildren().add(inner);
        return card;
    }

    /** Ambil label nilai dari kartu stat */
    private Label getValueLabel(VBox card) {
        HBox inner = (HBox) card.getChildren().get(0);
        VBox texts  = (VBox) inner.getChildren().get(1);
        return (Label) texts.getChildren().get(1);
    }

    // ── Bar Chart Menu Terlaris ─────────────────────────────────────────────

    private void buildBarChart() {
        barChartBox.getChildren().clear();

        Map<String, Integer> menuCount = new LinkedHashMap<>();
        DataStore.TRANSACTIONS.forEach(tx -> {
            for (String raw : tx.getItems().split(", ")) {
                String trimmed = raw.trim();
                String name;
                int qty = 1;
                try {
                    String[] parts = trimmed.split("x ", 2);
                    qty  = Integer.parseInt(parts[0].trim());
                    name = parts[1].trim();
                } catch (Exception e) { name = trimmed; }
                menuCount.merge(name, qty, Integer::sum);
            }
        });

        List<Map.Entry<String, Integer>> top5 = menuCount.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5).toList();

        int maxVal = top5.isEmpty() ? 1 : top5.get(0).getValue();

        for (Map.Entry<String, Integer> e : top5)
            barChartBox.getChildren().add(buildBarRow(e.getKey(), e.getValue(), maxVal));

        if (top5.isEmpty()) {
            Label empty = new Label("Belum ada data transaksi.");
            empty.setTextFill(Color.web("#8B6E5A"));
            barChartBox.getChildren().add(empty);
        }
    }

    private HBox buildBarRow(String name, int value, int maxVal) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label nameLbl = new Label(name);
        nameLbl.setFont(Font.font("Segoe UI", 12));
        nameLbl.setPrefWidth(145);
        nameLbl.setMinWidth(145);
        nameLbl.setWrapText(true);

        StackPane barBg = new StackPane();
        barBg.setMinHeight(14);
        barBg.setMaxHeight(14);
        barBg.getStyleClass().add("bar-bg");
        HBox.setHgrow(barBg, Priority.ALWAYS);

        Region fill = new Region();
        fill.setMinHeight(14);
        fill.setMaxHeight(14);
        fill.setStyle("-fx-background-color:#5C3D2E; -fx-background-radius:4;");
        double pct = maxVal > 0 ? (double) value / maxVal : 0;
        fill.prefWidthProperty().bind(barBg.widthProperty().multiply(pct));
        barBg.getChildren().add(fill);
        StackPane.setAlignment(fill, Pos.CENTER_LEFT);

        Label countLbl = new Label(value + "x");
        countLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        countLbl.setTextFill(Color.web("#5C3D2E"));
        countLbl.setPrefWidth(38);

        row.getChildren().addAll(nameLbl, barBg, countLbl);
        return row;
    }

    // ── Metode Pembayaran ───────────────────────────────────────────────────

    private void buildMetodePembayaran() {
        metodePembayaranBox.getChildren().clear();

        Map<String, Long> methodCount = DataStore.TRANSACTIONS.stream()
                .collect(Collectors.groupingBy(Transaction::getMethod, Collectors.counting()));

        if (methodCount.isEmpty()) {
            Label empty = new Label("Belum ada data.");
            empty.setTextFill(Color.web("#8B6E5A"));
            metodePembayaranBox.getChildren().add(empty);
            return;
        }

        String[] dotColors = {"#C8956C", "#5C3D2E", "#3b82f6", "#8b5cf6"};
        int ci = 0;
        for (Map.Entry<String, Long> e : methodCount.entrySet()) {
            HBox mRow = new HBox(10);
            mRow.setAlignment(Pos.CENTER_LEFT);

            Region dot = new Region();
            dot.setPrefSize(10, 10);
            dot.setMinSize(10, 10);
            dot.setStyle("-fx-background-color:" + dotColors[ci % dotColors.length]
                    + "; -fx-background-radius:5;");

            Label mName = new Label(e.getKey());
            mName.setFont(Font.font("Segoe UI", 13));
            HBox.setHgrow(mName, Priority.ALWAYS);

            Label mCount = new Label(e.getValue() + " transaksi");
            mCount.setTextFill(Color.web("#8B6E5A"));
            mCount.setFont(Font.font("Segoe UI", 12));

            mRow.getChildren().addAll(dot, mName, mCount);
            metodePembayaranBox.getChildren().add(mRow);
            ci++;
        }
    }

    // ── Filter Periode ──────────────────────────────────────────────────────

    @FXML
    private void onPeriodeChanged() {
        String period = cbPeriode.getValue();
        switch (period) {
            case "Hari Ini" -> {
                int total = DataStore.TRANSACTIONS.stream().mapToInt(Transaction::getTotal).sum();
                int cnt   = DataStore.TRANSACTIONS.size();
                lblOmzetValue.setText(DataStore.formatRupiah(total));
                lblOrderValue.setText(String.valueOf(cnt));
                lblGrowthValue.setText("+12%");
                lblAvgValue.setText(cnt > 0 ? DataStore.formatRupiah(total / cnt) : "Rp 0");
            }
            case "Bulan Ini" -> {
                lblOmzetValue.setText("Rp 45.200.000");
                lblOrderValue.setText("1.840");
                lblGrowthValue.setText("+8%");
                lblAvgValue.setText("Rp 24.565");
            }
            case "Tahun Ini" -> {
                lblOmzetValue.setText("Rp 540.000.000");
                lblOrderValue.setText("22.000");
                lblGrowthValue.setText("+22%");
                lblAvgValue.setText("Rp 24.545");
            }
        }
        for (Label lbl : new Label[]{lblOmzetValue, lblOrderValue, lblGrowthValue, lblAvgValue})
            fadeIn(lbl);
    }

    private void fadeIn(Label lbl) {
        lbl.setOpacity(0.2);
        FadeTransition ft = new FadeTransition(Duration.millis(400), lbl);
        ft.setFromValue(0.2);
        ft.setToValue(1.0);
        ft.play();
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private void navigateTo(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);

            if (url == null) {
                throw new RuntimeException("FXML tidak ditemukan: " + fxmlPath);
            }

            Parent root = FXMLLoader.load(url);
            Stage stage = getCurrentStage();

            if (stage == null) {
                throw new RuntimeException("Stage tidak ditemukan!");
            }

            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Stage getCurrentStage() {
        if (lblUpdateTime.getScene() != null) return (Stage) lblUpdateTime.getScene().getWindow();
        return null;
    }
}
