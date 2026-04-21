package com.nasigoreng71.pos.data;

import com.nasigoreng71.pos.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DataStore {

    // ── Menu ──────────────────────────────────────────────────────────────
    public static final List<MenuItem> MENU_ITEMS = new ArrayList<>(Arrays.asList(
            new MenuItem(1,  "Nasgor Spesial 71", "makanan", 25000),
            new MenuItem(2,  "Nasgor Seafood",    "makanan", 32000),
            new MenuItem(3,  "Mie Goreng Jawa",   "makanan", 22000),
            new MenuItem(4,  "Nasgor Jawa",       "makanan", 20000),
            new MenuItem(5,  "Nasgor Oriental",   "makanan", 18000),
            new MenuItem(6,  "Es Teh Manis",      "minuman",  5000),
            new MenuItem(7,  "Jus Jeruk Murni",   "minuman", 15000),
            new MenuItem(8,  "Kopi Hitam",        "minuman", 10000),
            new MenuItem(9,  "Kentang Goreng",    "camilan", 12000),
            new MenuItem(10, "Kerupuk Kaleng",    "camilan",  2000)
    ));

    // ── Inventory ──────────────────────────────────────────────────────────
    public static final List<InventoryItem> INVENTORY = new ArrayList<>(Arrays.asList(
            new InventoryItem(1, "Beras Premium",  "Pokok",     45, "Kg",    10),
            new InventoryItem(2, "Telur Ayam",     "Lauk",       8, "Butir", 20),
            new InventoryItem(3, "Minyak Goreng",  "Bumbu",     12, "Liter",  5),
            new InventoryItem(4, "Kerupuk Udang",  "Pelengkap",  5, "Pack",   5),
            new InventoryItem(5, "Daging Ayam",    "Lauk",       2, "Kg",     5),
            new InventoryItem(6, "Bawang Merah",   "Bumbu",     15, "Kg",     2)
    ));

    // ── Transactions ───────────────────────────────────────────────────────
    public static final List<Transaction> TRANSACTIONS = new ArrayList<>(Arrays.asList(
            new Transaction("TX-0092", "10:30", "Dine In",  "2x Nasgor Spesial, 2x Es Teh",    66000,  "Tunai"),
            new Transaction("TX-0091", "10:15", "Take Away","1x Mie Goreng Jawa",               22000,  "QRIS"),
            new Transaction("TX-0090", "09:45", "Dine In",  "3x Nasgor Seafood, 3x Jus Jeruk", 120000, "Debit Card"),
            new Transaction("TX-0089", "09:30", "Dine In",  "1x Kopi Hitam",                   10000,  "Tunai"),
            new Transaction("TX-0088", "09:00", "Take Away","5x Nasgor Spesial",               125000,  "Tunai")
    ));

    private static int txCounter = 93;

    public static String nextTxId() {
        return String.format("TX-%04d", txCounter++);
    }

    public static String formatRupiah(int amount) {
        return "Rp " + String.format("%,d", amount).replace(",", ".");
    }
}
