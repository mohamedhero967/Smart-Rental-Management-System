package com.srms.backend.patterns.builder;

import com.srms.backend.model.ContractEntity;
import java.time.LocalDate;

public class ContractBuilder {
    private ContractEntity contract = new ContractEntity();

    public ContractBuilder withTenant(Long tenantId) {
        contract.setTenantId(tenantId);
        return this;
    }

    public ContractBuilder forProperty(Long propertyId) {
        contract.setPropertyId(propertyId);
        return this;
    }

    public ContractBuilder forMonths(int months) {
        contract.setStartDate(LocalDate.now());
        contract.setEndDate(LocalDate.now().plusMonths(months));
        return this;
    }

    public ContractEntity build() {
        return contract;
    }
}