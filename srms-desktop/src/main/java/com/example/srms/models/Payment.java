package com.example.srms.models;

public class Payment {
    private int id;
    private int contractId;
    private double amount;
    private String paymentMethod;
    private String paymentDate;

    public Payment(int id, int contractId, double amount, String paymentMethod, String paymentDate) {
        this.id = id;
        this.contractId = contractId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentDate = paymentDate;
    }
    public int getId() { return id; }
    public int getContractId() { return contractId; }
    public double getAmount() { return amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentDate() { return paymentDate; }
}