package com.nasigoreng71.pos.controller;

import com.nasigoreng71.pos.data.DataStore;
import com.nasigoreng71.pos.model.InventoryItem;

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
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller untuk Bahan.fxml
 * Manajemen stok bahan baku: tabel, tambah, edit, restock.
 */
public class BahanController implements Initializable {

    @FXML private HBox        warningBar;
    @FXML private Label       lblWarning;
    @FXML private TableView<InventoryItem> tabelBahan;
    @FXML private TableColumn<InventoryItem, String>  colNama;
    @FXML private TableColumn<InventoryItem, String>  colKategori;
    @FXML private TableColumn<InventoryItem, Integer> colStok;
    @FXML private TableColumn<InventoryItem, String>  colSatuan;
    @FXML private TableColumn<InventoryItem, String>  colStatus;
    @FXML private TableColumn<InventoryItem, Void>    colAksi;

    private ObservableList<InventoryItem> data;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        data = FXCollections.observableArrayList(DataStore.INVENTORY);
        setupColumns();
        tabelBahan.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        tabelBahan.setItems(data);
        setupRowFactory();
        updateWarningBar();
    }

    // ── Navigasi Sidebar ────────────────────────────────────────────────────

    @FXML private void onKasir()   { navigateTo("/com/nasigoreng71/pos/Kasir.fxml"); }
    @FXML private void onManajemenMenu() { navigateTo("/com/nasigoreng71/pos/ManajemenMenu.fxml"); }
    @FXML private void onBahan()   { /* halaman ini */ }
    @FXML private void onRiwayat() { navigateTo("/com/nasigoreng71/pos/Riwayat.fxml"); }
    @FXML private void onLaporan() { navigateTo("/com/nasigoreng71/pos/Laporan.fxml"); }

    // ── Setup Kolom ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void setupColumns() {

        colNama.setCellValueFactory(new PropertyValueFactory<>("name"));
        colNama.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v);
                setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            }
        });

        colKategori.setCellValueFactory(new PropertyValueFactory<>("category"));
        colKategori.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label badge = new Label(v);
                badge.getStyleClass().add("badge-cat");
                badge.getStyleClass().add(switch (v) {
                    case "Pokok"     -> "badge-blue";
                    case "Lauk"      -> "badge-yellow";
                    case "Bumbu"     -> "badge-gray";
                    default          -> "badge-orange";
                });
                setGraphic(badge); setText(null);
            }
        });

        colStok.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStok.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                InventoryItem item = getTableView().getItems().get(getIndex());
                setText(String.valueOf(v));
                setFont(Font.font("Segoe UI", item.isLowStock() ? FontWeight.BOLD : FontWeight.NORMAL, 13));
                setTextFill(item.isLowStock() ? Color.web("#7f1d1d") : Color.web("#3B2414"));
            }
        });

        colSatuan.setCellValueFactory(new PropertyValueFactory<>("unit"));

        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label badge = new Label(v);
                badge.getStyleClass().add(v.contains("Menipis") ? "badge-red" : "badge-green");
                setGraphic(badge); setText(null);
            }
        });

        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btnEdit    = new Button("Edit");
            private final Button btnRestock = new Button("Restock");
            private final HBox   box        = new HBox(6, btnEdit, btnRestock);

            {
                btnEdit.getStyleClass().add("btn-table-edit");
                btnRestock.getStyleClass().add("btn-table-restock");
                box.setAlignment(Pos.CENTER_RIGHT);
                btnEdit.setOnAction(e -> showEditDialog(getTableView().getItems().get(getIndex())));
                btnRestock.setOnAction(e -> showRestockDialog(getTableView().getItems().get(getIndex())));
            }

            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (empty) { setGraphic(null); return; }
                btnRestock.setVisible(getTableView().getItems().get(getIndex()).isLowStock());
                setGraphic(box);
            }
        });
    }

    private void setupRowFactory() {
        tabelBahan.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(InventoryItem item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().remove("row-low-stock");
                if (!empty && item != null && item.isLowStock())
                    getStyleClass().add("row-low-stock");
            }
        });
    }

    // ── Warning Bar ─────────────────────────────────────────────────────────

    private void updateWarningBar() {
        long low = DataStore.INVENTORY.stream().filter(InventoryItem::isLowStock).count();
        if (low > 0) {
            lblWarning.setText(low + " bahan membutuhkan restock segera!");
            warningBar.setVisible(true);
            warningBar.setManaged(true);
        } else {
            warningBar.setVisible(false);
            warningBar.setManaged(false);
        }
    }

    // ── Dialog Tambah ───────────────────────────────────────────────────────

    @FXML
    private void onTambahBahan() {
        Dialog<InventoryItem> dlg = new Dialog<>();
        dlg.setTitle("Tambah Bahan Baku");
        dlg.setHeaderText("Masukkan data bahan baru");

        GridPane grid = buildFormGrid();
        TextField tfNama  = new TextField(); tfNama.setPromptText("cth: Cabai Merah");
        TextField tfKat   = new TextField(); tfKat.setPromptText("cth: Bumbu");
        TextField tfStok  = new TextField(); tfStok.setPromptText("cth: 10");
        TextField tfSat   = new TextField(); tfSat.setPromptText("cth: Kg");
        TextField tfMin   = new TextField(); tfMin.setPromptText("cth: 3");

        grid.addRow(0, new Label("Nama Bahan:"),   tfNama);
        grid.addRow(1, new Label("Kategori:"),     tfKat);
        grid.addRow(2, new Label("Stok Awal:"),    tfStok);
        grid.addRow(3, new Label("Satuan:"),       tfSat);
        grid.addRow(4, new Label("Stok Minimum:"), tfMin);
        for (TextField tf : new TextField[]{tfNama, tfKat, tfStok, tfSat, tfMin}) {
            tf.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(tf, Priority.ALWAYS);
        }

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(btn -> {
            if (btn != ButtonType.OK) return null;
            try {
                return new InventoryItem(DataStore.INVENTORY.size() + 1,
                        tfNama.getText().trim(), tfKat.getText().trim(),
                        Integer.parseInt(tfStok.getText().trim()),
                        tfSat.getText().trim(),
                        Integer.parseInt(tfMin.getText().trim()));
            } catch (Exception ex) { return null; }
        });

        dlg.showAndWait().ifPresent(item -> {
            if (item != null) { DataStore.INVENTORY.add(item); data.add(item); updateWarningBar(); }
        });
    }

    private void showEditDialog(InventoryItem item) {
        Dialog<Void> dlg = new Dialog<>();
        dlg.setTitle("Edit Bahan Baku");
        dlg.setHeaderText("Edit: " + item.getName());

        GridPane grid = buildFormGrid();
        TextField tfNama  = new TextField(item.getName());
        TextField tfKat   = new TextField(item.getCategory());
        TextField tfStok  = new TextField(String.valueOf(item.getStock()));
        TextField tfSat   = new TextField(item.getUnit());
        TextField tfMin   = new TextField(String.valueOf(item.getMinStock()));

        grid.addRow(0, new Label("Nama:"),         tfNama);
        grid.addRow(1, new Label("Kategori:"),     tfKat);
        grid.addRow(2, new Label("Stok:"),         tfStok);
        grid.addRow(3, new Label("Satuan:"),       tfSat);
        grid.addRow(4, new Label("Stok Minimum:"), tfMin);
        for (TextField tf : new TextField[]{tfNama, tfKat, tfStok, tfSat, tfMin}) {
            tf.setMaxWidth(Double.MAX_VALUE);
            GridPane.setHgrow(tf, Priority.ALWAYS);
        }

        dlg.getDialogPane().setContent(grid);
        dlg.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dlg.setResultConverter(b -> null);
        dlg.showAndWait();

        try {
            item.setName(tfNama.getText().trim());
            item.setCategory(tfKat.getText().trim());
            item.setStock(Integer.parseInt(tfStok.getText().trim()));
            item.setUnit(tfSat.getText().trim());
            item.setMinStock(Integer.parseInt(tfMin.getText().trim()));
            tabelBahan.refresh();
            updateWarningBar();
        } catch (Exception ignored) {}
    }

    private void showRestockDialog(InventoryItem item) {
        TextInputDialog dlg = new TextInputDialog("50");
        dlg.setTitle("Restock");
        dlg.setHeaderText("Restock: " + item.getName());
        dlg.setContentText("Jumlah tambahan (" + item.getUnit() + "):");
        dlg.showAndWait().ifPresent(val -> {
            try {
                int add = Integer.parseInt(val.trim());
                if (add <= 0) return;
                item.setStock(item.getStock() + add);
                tabelBahan.refresh();
                updateWarningBar();
                Alert ok = new Alert(Alert.AlertType.INFORMATION);
                ok.setHeaderText(null);
                ok.setContentText("✅  Stok " + item.getName() + " sekarang: " + item.getStock() + " " + item.getUnit());
                ok.showAndWait();
            } catch (NumberFormatException ignored) {}
        });
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private GridPane buildFormGrid() {
        GridPane g = new GridPane();
        g.setHgap(10); g.setVgap(10);
        g.setPadding(new Insets(16));
        ColumnConstraints c1 = new ColumnConstraints(); c1.setMinWidth(120);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c1, c2);
        return g;
    }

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
        if (lblWarning.getScene() != null) return (Stage) lblWarning.getScene().getWindow();
        if (tabelBahan.getScene() != null) return (Stage) tabelBahan.getScene().getWindow();
        return null;
    }
}
