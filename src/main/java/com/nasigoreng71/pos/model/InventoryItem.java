package com.nasigoreng71.pos.model;

public class InventoryItem {
    private int    id;
    private String name;
    private String category;
    private int    stock;
    private String unit;
    private int    minStock;

    public InventoryItem(int id, String name, String category,
                         int stock, String unit, int minStock) {
        this.id       = id;
        this.name     = name;
        this.category = category;
        this.stock    = stock;
        this.unit     = unit;
        this.minStock = minStock;
    }

    public int    getId()          { return id; }
    public String getName()        { return name; }
    public void   setName(String n){ this.name = n; }
    public String getCategory()    { return category; }
    public void   setCategory(String c){ this.category = c; }
    public int    getStock()       { return stock; }
    public void   setStock(int s)  { this.stock = s; }
    public String getUnit()        { return unit; }
    public void   setUnit(String u){ this.unit = u; }
    public int    getMinStock()    { return minStock; }
    public void   setMinStock(int m){ this.minStock = m; }

    public boolean isLowStock()  { return stock <= minStock; }
    public String  getStatus()   { return isLowStock() ? "⚠  Menipis" : "✔  Aman"; }
}
