package com.nasigoreng71.pos.controller;

import com.nasigoreng71.pos.data.DataStore;
import com.nasigoreng71.pos.model.Transaction;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller untuk Riwayat.fxml
 * Menampilkan tabel semua transaksi, pencarian, dan struk.
 */
public class RiwayatController implements Initializable {

    @FXML private TextField    tfSearch;
    @FXML private Label        lblJumlahTrx;
    @FXML private Label        lblTotalPendapatan;
    @FXML private TableView<Transaction>           tabelRiwayat;
    @FXML private TableColumn<Transaction, String> colId;
    @FXML private TableColumn<Transaction, String> colWaktu;
    @FXML private TableColumn<Transaction, String> colTipe;
    @FXML private TableColumn<Transaction, String> colItem;
    @FXML private TableColumn<Transaction, String> colTotal;
    @FXML private TableColumn<Transaction, String> colMetode;
    @FXML private TableColumn<Transaction, Void>   colAksi;

    private ObservableList<Transaction> data;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        data = FXCollections.observableArrayList(DataStore.TRANSACTIONS);
        setupColumns();
        tabelRiwayat.setItems(data);
        updateSummary(data);

        tfSearch.textProperty().addListener((o, ov, nv) -> {
            String kw = nv.toLowerCase().trim();
            ObservableList<Transaction> filtered = FXCollections.observableArrayList(
                    DataStore.TRANSACTIONS.stream()
                            .filter(t -> kw.isEmpty()
                                    || t.getId().toLowerCase().contains(kw)
                                    || t.getItems().toLowerCase().contains(kw))
                            .toList()
            );
            data.setAll(filtered);
            updateSummary(filtered);
        });
    }

    // ── Navigasi Sidebar ────────────────────────────────────────────────────

    @FXML private void onKasir()   { navigateTo("/com/nasigoreng71/pos/Kasir.fxml"); }
    @FXML private void onManajemenMenu() { navigateTo("/com/nasigoreng71/pos/ManajemenMenu.fxml"); }
    @FXML private void onBahan()   { navigateTo("/com/nasigoreng71/pos/Bahan.fxml"); }
    @FXML private void onRiwayat() { }
    @FXML private void onLaporan() { navigateTo("/com/nasigoreng71/pos/Laporan.fxml"); }

    // ── Setup Kolom ─────────────────────────────────────────────────────────

    @SuppressWarnings("unchecked")
    private void setupColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText("#" + v);
                setFont(Font.font("Courier New", FontWeight.BOLD, 12));
                setTextFill(Color.web("#8B6E5A"));
            }
        });

        colWaktu.setCellValueFactory(new PropertyValueFactory<>("time"));

        colTipe.setCellValueFactory(new PropertyValueFactory<>("type"));
        colTipe.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setGraphic(null); return; }
                Label badge = new Label(v);
                badge.getStyleClass().add(v.equals("Dine In") ? "badge-blue" : "badge-orange");
                setGraphic(badge); setText(null);
            }
        });

        colItem.setCellValueFactory(new PropertyValueFactory<>("items"));
        colItem.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                setText(empty ? null : v);
                setTextFill(Color.web("#8B6E5A"));
            }
        });

        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("formattedTotal"));
        colTotal.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                setText(v);
                setFont(Font.font("Segoe UI", FontWeight.BOLD, 13));
            }
        });

        colMetode.setCellValueFactory(new PropertyValueFactory<>("method"));

        colAksi.setCellFactory(col -> new TableCell<>() {
            private final Button btn = new Button("Lihat Struk");
            {
                btn.getStyleClass().add("btn-table-edit");
                btn.setOnAction(e -> showReceipt(getTableView().getItems().get(getIndex())));
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : btn);
            }
        });
    }

    private void updateSummary(ObservableList<Transaction> list) {
        int total = list.stream().mapToInt(Transaction::getTotal).sum();
        lblJumlahTrx.setText("Total Transaksi: " + list.size());
        lblTotalPendapatan.setText("Total Pendapatan: " + DataStore.formatRupiah(total));
    }

    private void showReceipt(Transaction tx) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Struk Transaksi");
        a.setHeaderText("🧾  Struk #" + tx.getId());
        a.setContentText(
                "Waktu    :  " + tx.getTime()           + "\n" +
                "Tipe     :  " + tx.getType()           + "\n" +
                "Item     :  " + tx.getItems()          + "\n" +
                "Metode   :  " + tx.getMethod()         + "\n" +
                "─────────────────────────────\n" +
                "TOTAL    :  " + tx.getFormattedTotal()
        );
        a.showAndWait();
    }

    private void navigateTo(String fxmlPath) {
        try {
            System.out.println("➡️ Load: " + fxmlPath);

            var url = getClass().getResource(fxmlPath);

            if (url == null) {
                System.out.println("❌ FXML TIDAK DITEMUKAN!");
                return;
            }

            Parent root = FXMLLoader.load(url);
            Stage stage = getCurrentStage();

            if (stage != null) {
                stage.setScene(new Scene(root));
            }

        } catch (Exception e) {
            System.out.println("❌ ERROR RIWAYAT:");
            e.printStackTrace();
        }
    }

    private Stage getCurrentStage() {
        if (tfSearch.getScene() != null) return (Stage) tfSearch.getScene().getWindow();
        return null;
    }
}
