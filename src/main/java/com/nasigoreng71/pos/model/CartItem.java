package com.nasigoreng71.pos.model;

public class CartItem {
    private MenuItem menuItem;
    private int      qty;

    public CartItem(MenuItem menuItem) {
        this.menuItem = menuItem;
        this.qty      = 1;
    }

    public MenuItem getMenuItem()  { return menuItem; }
    public int      getQty()       { return qty; }
    public void     setQty(int q)  { this.qty = q; }
    public void     increment()    { qty++; }
    public void     decrement()    { if (qty > 1) qty--; }

    public int    getSubtotal()          { return menuItem.getPrice() * qty; }
    public String getFormattedSubtotal() {
        return "Rp " + String.format("%,d", getSubtotal()).replace(",", ".");
    }
}
