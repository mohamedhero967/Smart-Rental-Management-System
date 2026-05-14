package com.example.srms.models;

public class Contract {
    private int id;
    private int tenantId;
    private int propertyId;
    private String startDate;
    private String endDate;
    private double totalAmount;
    private boolean isSigned;

    public Contract(int id, int tenantId, int propertyId, String startDate, String endDate, double totalAmount, boolean isSigned) {
        this.id = id;
        this.tenantId = tenantId;
        this.propertyId = propertyId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalAmount = totalAmount;
        this.isSigned = isSigned;
    }
    public int getId() { return id; }
    public int getTenantId() { return tenantId; }
    public int getPropertyId() { return propertyId; }
    public String getStartDate() { return startDate; }
    public String getEndDate() { return endDate; }
    public double getTotalAmount() { return totalAmount; }
    public boolean isSigned() { return isSigned; }
}