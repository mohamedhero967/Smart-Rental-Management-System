package com.srms.backend;

import com.srms.backend.model.PropertyEntity;
import com.srms.backend.model.UserEntity;
import com.srms.backend.repository.PropertyRepository;
import com.srms.backend.repository.UserRepository; // ضيف الـ Import ده
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository; // لازم تعرفه هنا

    // ضيف الـ UserRepository في الـ Constructor
    public DataLoader(PropertyRepository propertyRepository, UserRepository userRepository) {
        this.propertyRepository = propertyRepository;
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        // نتحقق لو مفيش مستخدمين، نكريت واحد تجريبي
        if (userRepository.count() == 0) {
            UserEntity tenant = new UserEntity();
            tenant.setUsername("tenant1");
            tenant.setPassword("123");
            tenant.setRole("TENANT");
            tenant.setEmail("tenant1@example.com");
            userRepository.save(tenant);
            System.out.println("✅ تم إضافة مستأجر تجريبي!");
        }

        // نتحقق لو مفيش عقارات، نكريت عقار تجريبي
        if (propertyRepository.count() == 0) {
            PropertyEntity p = new PropertyEntity();
            p.setTitle("Villa 707");
            p.setType("VILLA");
            p.setPricePerMonth(5000.0);
            p.setStatus("AVAILABLE");
            propertyRepository.save(p);
            System.out.println("✅ تم إضافة عقار تجريبي!");
        }
    }
}