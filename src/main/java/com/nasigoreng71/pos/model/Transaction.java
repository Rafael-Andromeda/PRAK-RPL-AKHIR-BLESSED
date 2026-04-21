package com.nasigoreng71.pos.model;

public class Transaction {
    private String id;
    private String time;
    private String type;
    private String items;
    private int    total;
    private String method;

    public Transaction(String id, String time, String type,
                       String items, int total, String method) {
        this.id     = id;
        this.time   = time;
        this.type   = type;
        this.items  = items;
        this.total  = total;
        this.method = method;
    }

    public String getId()             { return id; }
    public String getTime()           { return time; }
    public String getType()           { return type; }
    public String getItems()          { return items; }
    public int    getTotal()          { return total; }
    public String getMethod()         { return method; }
    public String getFormattedTotal() {
        return "Rp " + String.format("%,d", total).replace(",", ".");
    }
}
