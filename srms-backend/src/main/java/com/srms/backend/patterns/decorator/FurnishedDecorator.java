package com.srms.backend.patterns.decorator;

public class FurnishedDecorator implements PriceCalculator {
    @Override
    public double calculate(double basePrice) {
        return basePrice + 500.0; // بيزود 500 جنيه لو مفروشة
    }
}