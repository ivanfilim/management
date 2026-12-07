package com.apress.crm.management.repository;

import com.apress.crm.management.model.Company;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CompanyRepository implements Repository<Company, UUID> {

    private final Map<UUID, Company> companies = new ConcurrentHashMap<>();

    @Override
    public Company save(Company entity) {
        companies.put(entity.companyId(), entity);
        return entity;
    }

    @Override
    public Company findById(UUID uuid) {
        return companies.get(uuid);
    }

    @Override
    public Iterable<Company> findAll() {
        return companies.values();
    }

    @Override
    public void deleteById(UUID uuid) {
        companies.remove(uuid);
    }
}
