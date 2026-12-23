package com.apress.crm.management.repository;

import com.apress.crm.management.model.Customer;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class CustomerRepository implements Repository<Customer, UUID> {

    private final JdbcClient jdbcClient;

    public CustomerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Customer save(Customer entity) {
        UUID id = entity.customerId() != null ? entity.customerId() : UUID.randomUUID();
        Customer toSave = new Customer(
                id,
                entity.firstName(),
                entity.lastName(),
                entity.jobTitle(),
                entity.email(),
                entity.phone(),
                entity.companyId()
        );
        int updated = jdbcClient.sql(
                "UPDATE customer SET first_name = ?, last_name = ?, " +
                "job_title = ?, email = ?, phone = ?, company_id = ? " +
                "WHERE  customer_id = ?"
        ).params(
                toSave.firstName(),
                toSave.lastName(),
                toSave.jobTitle(),
                toSave.email(),
                toSave.phone(),
                toSave.companyId(),
                id
        ).update();
        if (updated == 0) {
            jdbcClient.sql(
                    "INSERT INTO customer " +
                    "(customer_id, first_name, last_name, job_title, email, phone, company_id) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)"
            ).params(
                    id,
                    toSave.firstName(),
                    toSave.lastName(),
                    toSave.jobTitle(),
                    toSave.email(),
                    toSave.phone(),
                    toSave.companyId()
            ).update();
        }
        return toSave;
    }

    @Override
    public Customer findById(UUID id) {
        return jdbcClient.sql("SELECT * FROM customer WHERE customer_id = :id")
                .param("id", id)
                .query(Customer.class)
                .optional()
                .orElse(null);
    }

    @Override
    public Iterable<Customer> findAll() {
        return jdbcClient.sql("SELECT * FROM customer")
                .query(Customer.class)
                .list();
    }

    @Override
    public void deleteById(UUID uuid) {
        jdbcClient.sql("DELETE * FROM customer WHERE customer_id = :id")
                .param("id", uuid)
                .update();
    }

    public void saveAll(Iterable<Customer> entities) {
        entities.forEach(this::save);
    }
}
