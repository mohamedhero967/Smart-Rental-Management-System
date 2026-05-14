package com.srms.backend.patterns.factory;

import com.srms.backend.model.PropertyEntity;

public class PropertyFactory {
    // خلي الميثود تأخذ 3 باراميترز عشان تطابق الـ Controller
    public static PropertyEntity createProperty(String type, String title, Double price) {
        PropertyEntity property = new PropertyEntity();
        property.setTitle(title);
        property.setPricePerMonth(price);
        property.setStatus("AVAILABLE");

        if (type.equalsIgnoreCase("VILLA")) {
            property.setType("VILLA");
        } else if (type.equalsIgnoreCase("SHOP")) {
            property.setType("SHOP");
        } else {
            property.setType("APARTMENT");
        }
        return property;
    }
}