package com.srms.backend.strategy;

import com.srms.backend.model.NotificationEntity;
import com.srms.backend.repository.NotificationRepository;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;

// واجهة الاستراتيجية المشتركة
interface PaymentStrategy {
    void pay(double amount);
}

class CashPayment implements PaymentStrategy {
    @Override public void pay(double amount) { System.out.println("Processing Cash payment of $" + amount); }
}

class VisaPayment implements PaymentStrategy {
    @Override public void pay(double amount) { System.out.println("Processing Visa external gateway payment of $" + amount); }
}

class WalletPayment implements PaymentStrategy {
    @Override public void pay(double amount) { System.out.println("Processing Mobile Wallet transaction of $" + amount); }
}

// الـ Subject المسؤول عن الـ Observer Pattern لإخطار النظام بالتغييرات
