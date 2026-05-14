package com.srms.backend.model;

import lombok.Getter;

@Getter
public class Contract {
    private String tenantName;
    private String propertyTitle;
    private double price;
    private String startDate;
    private String endDate;

    // Constructor private عشان ميتعملش ليه new غير من الـ Builder
    private Contract(ContractBuilder builder) {
        this.tenantName = builder.tenantName;
        this.propertyTitle = builder.propertyTitle;
        this.price = builder.price;
        this.startDate = builder.startDate;
        this.endDate = builder.endDate;
    }

    // كلاس الـ Builder الداخلي
    public static class ContractBuilder {
        private String tenantName;
        private String propertyTitle;
        private double price;
        private String startDate;
        private String endDate;

        public ContractBuilder setTenant(String name) { this.tenantName = name; return this; }
        public ContractBuilder setProperty(String title) { this.propertyTitle = title; return this; }
        public ContractBuilder setPrice(double price) { this.price = price; return this; }
        public ContractBuilder setDates(String start, String end) {
            this.startDate = start;
            this.endDate = end;
            return this;
        }

        public Contract build() {
            return new Contract(this);
        }
    }
}