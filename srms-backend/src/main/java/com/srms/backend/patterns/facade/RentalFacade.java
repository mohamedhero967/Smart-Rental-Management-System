package com.srms.backend.patterns.facade;

import com.srms.backend.patterns.builder.ContractBuilder;
import com.srms.backend.repository.*;
import com.srms.backend.model.*;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class RentalFacade {
    private final PropertyRepository pRepo;
    private final ContractRepository cRepo;

    public RentalFacade(PropertyRepository pRepo, ContractRepository cRepo) {
        this.pRepo = pRepo;
        this.cRepo = cRepo;
    }

    // تأكد أن الاسم هنا هو performFullRental
    public void performFullRental(Long propertyId, Long tenantId, int months) {
        // 1. تحديث حالة العقار
        PropertyEntity p = pRepo.findById(propertyId)
                .orElseThrow(() -> new RuntimeException("Property not found"));
        p.setStatus("RENTED");
        pRepo.save(p);

        // 2. إنشاء العقد باستخدام الـ Builder
        // تأكد أن ميثودات الـ Builder تطابق المكتوب هنا
        ContractEntity contract = new ContractBuilder()
                .withTenant(tenantId)
                .forProperty(propertyId)
                .forMonths(months)
                .build();

        contract.setTotalAmount(p.getPricePerMonth() * months);
        cRepo.save(contract);
    }
}