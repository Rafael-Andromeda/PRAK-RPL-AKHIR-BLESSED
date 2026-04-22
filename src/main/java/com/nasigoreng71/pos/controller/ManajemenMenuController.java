package com.nasigoreng71.pos.controller;

import com.nasigoreng71.pos.data.DataStore;
import com.nasigoreng71.pos.model.MenuItem;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller untuk ManajemenMenu.fxml
 * Fitur: tabel semua menu, tambah menu baru, edit menu, hapus menu.
 */
public class ManajemenMenuController implements Initializable {

    @FXML private TableView<MenuItem>           tabelMenu;
    @FXML private TableColumn<MenuItem, Integer> colId;
    @FXML private TableColumn<MenuItem, String>  colNama;
    @FXML private TableColumn<MenuItem, String>  colKategori;
    @FXML private TableColumn<MenuItem, String>  colHarga;
    @FXML private TableColumn<MenuItem, Void>    colAksi;
    @FXML private Label lblJumlahMenu;

    private ObservableList<MenuItem> data;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        data = FXCollections.observableArrayList(DataStore.MENU_ITEMS);
        setupColumns();
        tabelMenu.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tabelMenu.setItems(data);
        updateJumlahMenu();
    }

    // ── Navigasi Sidebar ────────────────────────────────────────────────────

    @FXML private void onKasir()         { navigateTo("/com/nasigoreng71/pos/Kasir.fxml"); }
    @FXML private void onManajemenMenu() { /* halaman ini */ }
    @FXML private void onBahan()         { navigateTo("/com/nasigoreng71/pos/Bahan.fxml"); }
    @FXML private void onRiwayat()       { navigateTo("/com/nasigoreng71/pos/Riwayat.fxml"); }
    @FXML private void onLaporan()       { navigateTo("/com/nasigoreng71/pos/Laporan.fxml"); }

    // ── Setup Kolom ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void setupColumns() {

        // ID
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(String.valueOf(v));
                setTextFill(javafx.scene.paint.Color.web("#8B6E5A"));
                setFont(Font.font("Segoe UI", FontWeight.BOLD, 12));
            }
        });

        // Nama
        colNama.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNama.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v);
                setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            }
        });

        // Kategori (badge)
        colKategori.setCellValueFactory(new PropertyValueFactory<>("category"));
        colKategori.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label badge = new Label(categoryLabel(v));
                badge.getStyleClass().add("badge-cat");
                badge.getStyleClass().add(switch (v) {
                    case "makanan" -> "badge-orange";
                    case "minuman" -> "badge-blue";
                    default        -> "badge-green";
                });
                setGraphic(badge); setText(null);
            }
        });

        // Harga
        colHarga.setCellValueFactory(new PropertyValueFactory<>("formattedPrice"));
        colHarga.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v);
                setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
                setTextFill(javafx.scene.paint.Color.web("#7f1d1d"));
            }
        });

        // Aksi: Edit + Hapus
        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit  = new Button("Edit");
            private final Button btnHapus = new Button("Hapus");
            private final HBox   box      = new HBox(6, btnEdit, btnHapus);

            {
                btnEdit.getStyleClass().add("btn-table-edit");
                btnHapus.getStyleClass().add("btn-table-hapus");
                box.setAlignment(Pos.CENTER_RIGHT);

                btnEdit.setOnAction(e -> showEditDialog(getTableView().getItems().get(getIndex())));
                btnHapus.setOnAction(e -> hapusMenu(getTableView().getItems().get(getIndex())));
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    // ── Tombol Tambah Menu ──────────────────────────────────────────────────

    @FXML
    private void onTambahMenu() {
        Dialog<MenuItem> dlg = new Dialog<>();
        dlg.setTitle("Tambah Menu Baru");
        dlg.setHeaderText("Masukkan data menu baru");

        GridPane grid = buildFormGrid();

        TextField    tfNama   = new TextField();  tfNama.setPromptText("cth: Nasgor Kampung");
        ComboBox<String> cbKat = new ComboBox<>();
        cbKat.getItems().addAll("makanan", "minuman", "camilan");
        cbKat.setValue("makanan");
        cbKat.setMaxWidth(Double.MAX_VALUE);
        TextField tfHarga = new TextField(); tfHarga.setPromptText("cth: 20000");

        grid.addRow(0, new Label("Nama Menu:"), tfNama);
        grid.addRow(1, new Label("Kategori:"),  cbKat);
        grid.addRow(2, new Label("Harga (Rp):"), tfHarga);

        for (TextField tf : new TextField[]{tfNama, tfHarga}) {
            tf.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(tf, Priority.ALWAYS);
        }
        GridPane.setHgrow(cbKat, Priority.ALWAYS);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        // Validasi sebelum OK
        Button okBtn = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (tfNama.getText().trim().isEmpty()) {
                showWarn("Nama menu tidak boleh kosong!");
                e.consume();
                return;
            }
            try { Integer.parseInt(tfHarga.getText().trim()); }
            catch (NumberFormatException ex) {
                showWarn("Harga harus berupa angka!");
                e.consume();
            }
        });

        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            int newId = DataStore.MENU_ITEMS.stream().mapToInt(MenuItem::getId).max().orElse(0) + 1;
            return new MenuItem(newId,
                    tfNama.getText().trim(),
                    cbKat.getValue(),
                    Integer.parseInt(tfHarga.getText().trim()));
        });

        dlg.showAndWait().ifPresent(item -> {
            DataStore.MENU_ITEMS.add(item);
            data.add(item);
            updateJumlahMenu();
        });
    }

    // ── Dialog Edit ─────────────────────────────────────────────────────────

    private void showEditDialog(MenuItem item) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Edit Menu");
        dlg.setHeaderText("Edit: " + item.getName());

        GridPane grid = buildFormGrid();

        TextField    tfNama  = new TextField(item.getName());
        ComboBox<String> cbKat = new ComboBox<>();
        cbKat.getItems().addAll("makanan", "minuman", "camilan");
        cbKat.setValue(item.getCategory());
        cbKat.setMaxWidth(Double.MAX_VALUE);
        TextField tfHarga = new TextField(String.valueOf(item.getPrice()));

        grid.addRow(0, new Label("Nama Menu:"),  tfNama);
        grid.addRow(1, new Label("Kategori:"),   cbKat);
        grid.addRow(2, new Label("Harga (Rp):"), tfHarga);

        for (TextField tf : new TextField[]{tfNama, tfHarga}) {
            tf.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(tf, Priority.ALWAYS);
        }
        GridPane.setHgrow(cbKat, Priority.ALWAYS);

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Button okBtn = (Button) dlg.getDialogPane().lookupButton(ButtonType.OK);
        okBtn.addEventFilter(javafx.event.ActionEvent.ACTION, e -> {
            if (tfNama.getText().trim().isEmpty()) {
                showWarn("Nama menu tidak boleh kosong!");
                e.consume();
                return;
            }
            try { Integer.parseInt(tfHarga.getText().trim()); }
            catch (NumberFormatException ex) {
                showWarn("Harga harus berupa angka!");
                e.consume();
            }
        });

        dlg.setResultConverter(b -> null);
        dlg.showAndWait();

        // Terapkan perubahan
        item.setName(tfNama.getText().trim());
        item.setCategory(cbKat.getValue());
        item.setPrice(Integer.parseInt(tfHarga.getText().trim()));
        tabelMenu.refresh();
    }

    // ── Hapus Menu ──────────────────────────────────────────────────────────

    private void hapusMenu(MenuItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Hapus menu \"" + item.getName() + "\"?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText(null);
        confirm.showAndWait().filter(r -> r == ButtonType.YES).ifPresent(r -> {
            DataStore.MENU_ITEMS.remove(item);
            data.remove(item);
            updateJumlahMenu();
        });
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private void updateJumlahMenu() {
        lblJumlahMenu.setText("Total Menu: " + data.size() + " item");
    }

    private String categoryLabel(String cat) {
        return switch (cat) {
            case "makanan" -> "🍛  Makanan";
            case "minuman" -> "🥤  Minuman";
            default        -> "🍟  Camilan";
        };
    }

    private GridPane buildFormGrid() {
        GridPane g = new GridPane();
        g.setHgap(12); g.setVgap(10);
        g.setPadding(new Insets(16));
        ColumnConstraints c1 = new ColumnConstraints(); c1.setMinWidth(110);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS); c2.setMinWidth(220);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

    private void showWarn(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK);
        a.setHeaderText(null); a.showAndWait();
    }

    private void navigateTo(String fxmlPath) {
        try {
            URL url = getClass().getResource(fxmlPath);

            if (url == null) {
                throw new RuntimeException("FXML tidak ditemukan: " + fxmlPath);
            }

            Parent root  = FXMLLoader.load(url);
            Stage  stage = (Stage) tabelMenu.getScene().getWindow();
            stage.setScene(new Scene(root));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
