package com.nasigoreng71.pos.controller;

import com.nasigoreng71.pos.data.DataStore;
import com.nasigoreng71.pos.model.CartItem;
import com.nasigoreng71.pos.model.MenuItem;
import com.nasigoreng71.pos.model.Transaction;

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

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Controller untuk Kasir.fxml
 * Halaman utama POS: grid menu, keranjang belanja, proses pembayaran.
 */
public class KasirController implements Initializable {

    @FXML private Label      lblTanggal;
    @FXML private TextField  tfSearch;
    @FXML private FlowPane   menuGrid;
    @FXML private Label      lblOrderNum;
    @FXML private VBox       cartList;
    @FXML private Label      lblSubtotal;
    @FXML private Label      lblPajak;
    @FXML private Label      lblTotal;
    @FXML private ToggleButton btnCatSemua;
    @FXML private ToggleButton btnCatMakanan;
    @FXML private ToggleButton btnCatMinuman;
    @FXML private ToggleButton btnCatCamilan;

    private final List<CartItem> cart = new ArrayList<>();
    private String activeCategory = "semua";

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        lblTanggal.setText(LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"))));
        lblOrderNum.setText("Pesanan #" + DataStore.nextTxId());
        tfSearch.textProperty().addListener((o, ov, nv) -> renderMenu());
        renderMenu();
        renderCart();
    }

    // ── Navigasi Sidebar ────────────────────────────────────────────────────

    @FXML private void onKasir() { /* halaman ini */ }

    @FXML private void onManajemenMenu() {
        navigateTo("/com/nasigoreng71/pos/ManajemenMenu.fxml");
    }

    @FXML private void onBahan() {
        navigateTo("/com/nasigoreng71/pos/Bahan.fxml");
    }

    @FXML private void onRiwayat() {
        navigateTo("/com/nasigoreng71/pos/Riwayat.fxml");
    }

    @FXML private void onLaporan() {
        navigateTo("/com/nasigoreng71/pos/Laporan.fxml");
    }

    // ── Filter Kategori ─────────────────────────────────────────────────────

    @FXML private void onCatSemua()   { setCategory("semua",   btnCatSemua); }
    @FXML private void onCatMakanan() { setCategory("makanan", btnCatMakanan); }
    @FXML private void onCatMinuman() { setCategory("minuman", btnCatMinuman); }
    @FXML private void onCatCamilan() { setCategory("camilan", btnCatCamilan); }

    private void setCategory(String cat, ToggleButton active) {
        activeCategory = cat;
        for (ToggleButton b : new ToggleButton[]{btnCatSemua, btnCatMakanan, btnCatMinuman, btnCatCamilan}) {
            b.getStyleClass().remove("cat-btn-active");
            b.setSelected(false);
        }
        active.getStyleClass().add("cat-btn-active");
        active.setSelected(true);
        renderMenu();
    }

    // ── Render Menu Grid ────────────────────────────────────────────────────

    private void renderMenu() {
        menuGrid.getChildren().clear();
        String kw = tfSearch.getText().toLowerCase().trim();
        DataStore.MENU_ITEMS.stream()
                .filter(m -> activeCategory.equals("semua") || m.getCategory().equals(activeCategory))
                .filter(m -> kw.isEmpty() || m.getName().toLowerCase().contains(kw))
                .forEach(m -> menuGrid.getChildren().add(buildMenuCard(m)));
    }

    private VBox buildMenuCard(MenuItem item) {
        VBox card = new VBox();
        card.getStyleClass().add("menu-card");
        card.setPrefWidth(155);
        card.setMaxWidth(155);
        card.setCursor(javafx.scene.Cursor.HAND);
        card.setOnMouseClicked(e -> addToCart(item));

        StackPane img = new StackPane();
        img.setPrefHeight(90);
        img.getStyleClass().add("menu-card-img");
        Label emoji = new Label(categoryEmoji(item.getCategory()));
        emoji.setFont(Font.font(36));
        img.getChildren().add(emoji);

        VBox info = new VBox(4);
        info.setPadding(new Insets(10));
        Label name = new Label(item.getName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        name.setWrapText(true);

        HBox priceRow = new HBox();
        priceRow.setAlignment(Pos.CENTER_LEFT);
        Label price = new Label(item.getFormattedPrice());
        price.getStyleClass().add("price-label");
        HBox.setHgrow(price, Priority.ALWAYS);
        Button addBtn = new Button("+");
        addBtn.getStyleClass().add("btn-add");
        addBtn.setOnAction(e -> addToCart(item));
        priceRow.getChildren().addAll(price, addBtn);

        info.getChildren().addAll(name, priceRow);
        card.getChildren().addAll(img, info);
        return card;
    }

    // ── Keranjang ───────────────────────────────────────────────────────────

    private void addToCart(MenuItem item) {
        CartItem existing = cart.stream()
                .filter(c -> c.getMenuItem().getId() == item.getId())
                .findFirst().orElse(null);
        if (existing != null) existing.increment();
        else cart.add(new CartItem(item));
        renderCart();
    }

    private void renderCart() {
        cartList.getChildren().clear();
        int subtotal = 0;

        if (cart.isEmpty()) {
            Label empty = new Label("Keranjang kosong\nTap menu untuk menambah");
            empty.setTextAlignment(TextAlignment.CENTER);
            empty.setTextFill(Color.web("#8B6E5A"));
            empty.setAlignment(Pos.CENTER);
            empty.setMaxWidth(Double.MAX_VALUE);
            empty.setPadding(new Insets(28, 0, 28, 0));
            cartList.getChildren().add(empty);
        } else {
            for (CartItem ci : cart) {
                subtotal += ci.getSubtotal();
                cartList.getChildren().add(buildCartRow(ci));
            }
        }

        int pajak = (int)(subtotal * 0.1);
        int total = subtotal + pajak;
        lblSubtotal.setText(DataStore.formatRupiah(subtotal));
        lblPajak.setText(DataStore.formatRupiah(pajak));
        lblTotal.setText(DataStore.formatRupiah(total));
    }

    private HBox buildCartRow(CartItem ci) {
        HBox row = new HBox(10);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8));
        row.getStyleClass().add("cart-row");

        StackPane icon = new StackPane();
        icon.setPrefSize(40, 40);
        icon.setMinSize(40, 40);
        icon.getStyleClass().add("cart-row-icon");
        Label emojiLbl = new Label(categoryEmoji(ci.getMenuItem().getCategory()));
        emojiLbl.setFont(Font.font(18));
        icon.getChildren().add(emojiLbl);

        VBox detail = new VBox(2);
        HBox.setHgrow(detail, Priority.ALWAYS);
        Label name = new Label(ci.getMenuItem().getName());
        name.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        name.setWrapText(true);
        Label price = new Label(ci.getMenuItem().getFormattedPrice());
        price.getStyleClass().add("price-label-sm");
        detail.getChildren().addAll(name, price);

        HBox qtyBox = new HBox(5);
        qtyBox.setAlignment(Pos.CENTER);
        qtyBox.getStyleClass().add("qty-box");
        Button minus = new Button("−");
        minus.getStyleClass().add("qty-btn");
        Label qtyLbl = new Label(String.valueOf(ci.getQty()));
        qtyLbl.setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
        qtyLbl.setMinWidth(20);
        qtyLbl.setAlignment(Pos.CENTER);
        Button plus = new Button("+");
        plus.getStyleClass().add("qty-btn-green");

        minus.setOnAction(e -> {
            if (ci.getQty() <= 1) cart.remove(ci);
            else ci.decrement();
            renderCart();
        });
        plus.setOnAction(e -> { ci.increment(); renderCart(); });
        qtyBox.getChildren().addAll(minus, qtyLbl, plus);
        row.getChildren().addAll(icon, detail, qtyBox);
        return row;
    }

    // ── Tombol Aksi ─────────────────────────────────────────────────────────

    @FXML
    private void onClearCart() {
        if (cart.isEmpty()) return;
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "Yakin ingin mengosongkan keranjang?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText(null);
        c.showAndWait().filter(r -> r == ButtonType.YES).ifPresent(r -> { cart.clear(); renderCart(); });
    }

    @FXML
    private void onBatal() {
        if (cart.isEmpty()) return;
        Alert c = new Alert(Alert.AlertType.CONFIRMATION,
                "Yakin ingin membatalkan pesanan?", ButtonType.YES, ButtonType.NO);
        c.setHeaderText(null);
        c.showAndWait().filter(r -> r == ButtonType.YES).ifPresent(r -> { cart.clear(); renderCart(); });
    }

    @FXML
    private void onBayar() {
        if (cart.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Keranjang masih kosong!", ButtonType.OK).showAndWait();
            return;
        }
        int subtotal = cart.stream().mapToInt(CartItem::getSubtotal).sum();
        int pajak    = (int)(subtotal * 0.1);
        int total    = subtotal + pajak;

        ChoiceDialog<String> dlg = new ChoiceDialog<>("Tunai", "Tunai", "QRIS", "Debit Card", "Kartu Kredit");
        dlg.setTitle("Konfirmasi Pembayaran");
        dlg.setHeaderText("Pilih Metode Pembayaran");
        dlg.setContentText("Total: " + DataStore.formatRupiah(total));

        dlg.showAndWait().ifPresent(method -> {
            StringBuilder items = new StringBuilder();
            cart.forEach(c -> {
                if (items.length() > 0) items.append(", ");
                items.append(c.getQty()).append("x ").append(c.getMenuItem().getName());
            });
            String txId = DataStore.nextTxId();
            String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            DataStore.TRANSACTIONS.add(0, new Transaction(txId, time, "Dine In", items.toString(), total, method));

            Alert ok = new Alert(Alert.AlertType.INFORMATION);
            ok.setTitle("Pembayaran Berhasil");
            ok.setHeaderText("✅  Transaksi " + txId + " Berhasil!");
            ok.setContentText(
                    "Subtotal  :  " + DataStore.formatRupiah(subtotal) + "\n" +
                    "Pajak 10% :  " + DataStore.formatRupiah(pajak)    + "\n" +
                    "Total     :  " + DataStore.formatRupiah(total)     + "\n" +
                    "Metode    :  " + method
            );
            ok.showAndWait();
            cart.clear();
            lblOrderNum.setText("Pesanan #" + DataStore.nextTxId());
            renderCart();
        });
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private String categoryEmoji(String cat) {
        return switch (cat) {
            case "makanan" -> "🍛";
            case "minuman" -> "🥤";
            default        -> "🍟";
        };
    }

    private void navigateTo(String fxmlPath) {
        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.out.println("FXML tidak ditemukan: " + fxmlPath);
                return;
            }

            Parent root = FXMLLoader.load(resource);
            Stage stage = getCurrentStage();

            if (stage != null) {
                stage.setScene(new Scene(root));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Stage getCurrentStage() {
        if (lblTanggal.getScene() != null) {
            return (Stage) lblTanggal.getScene().getWindow();
        }
        return null;
    }
}
