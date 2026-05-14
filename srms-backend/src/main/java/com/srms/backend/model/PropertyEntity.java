package com.srms.backend.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "properties")
@Data
public class PropertyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private String description;
    private String type; // APARTMENT, VILLA, SHOP
    private Double pricePerMonth;
    private String status; // AVAILABLE, RENTED, MAINTENANCE
}