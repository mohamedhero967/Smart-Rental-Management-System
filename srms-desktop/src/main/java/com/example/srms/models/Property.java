package com.example.srms.models;

public class Property {
    private int id;
    private String title;
    private String type;
    private double pricePerMonth;
    private String status;

    public Property(int id, String title, String type, double pricePerMonth, String status) {
        this.id = id;
        this.title = title;
        this.type = type;
        this.pricePerMonth = pricePerMonth;
        this.status = status;
    }
    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getType() { return type; }
    public double getPricePerMonth() { return pricePerMonth; }
    public String getStatus() { return status; }
    @Override public String toString() { return title + " ($" + pricePerMonth + "/mo)"; }
}