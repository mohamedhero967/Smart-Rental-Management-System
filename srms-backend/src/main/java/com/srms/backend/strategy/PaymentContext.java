package com.srms.backend.strategy;

import com.srms.backend.model.NotificationEntity;
import com.srms.backend.repository.NotificationRepository;
import org.springframework.stereotype.Component;

@Component
public class PaymentContext {
    private PaymentStrategy strategy;
    private final NotificationRepository notificationRepository;

    public PaymentContext(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public void setPaymentStrategy(String method) {
        this.strategy = switch (method.toUpperCase()) {
            case "CASH" -> new CashPayment();
            case "VISA" -> new VisaPayment();
            case "WALLET" -> new WalletPayment();
            default -> throw new IllegalArgumentException("Unsupported payment method: " + method);
        };
    }

    public void executePayment(double amount, Long contractId) {
        if (strategy == null) throw new IllegalStateException("Payment strategy not selected.");
        strategy.pay(amount);

        // تطبيق الـ Observer: توليد وحفظ الإشعار تلقائياً في النظام عند الدفع
        NotificationEntity notification = new NotificationEntity();
        notification.setUserRole("ADMIN");
        notification.setMessage("New Payment Confirmed! Amount: $" + amount + " for Contract ID: " + contractId);
        notificationRepository.save(notification);
    }
}