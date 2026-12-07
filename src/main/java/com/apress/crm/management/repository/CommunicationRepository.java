package com.apress.crm.management.repository;

import com.apress.crm.management.model.Communication;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class CommunicationRepository implements Repository<Communication, UUID> {

    private final Map<UUID, Communication> communications = new ConcurrentHashMap<>();

    @Override
    public Communication save(Communication entity) {
        communications.put(entity.communicationId(), entity);
        return entity;
    }

    @Override
    public Communication findById(UUID uuid) {
        return communications.get(uuid);
    }

    @Override
    public Iterable<Communication> findAll() {
        return communications.values();
    }

    @Override
    public void deleteById(UUID uuid) {
        communications.remove(uuid);
    }

    public Iterable<Communication> findAllByCustomerId(UUID customerId) {
        return communications.values().stream()
                .filter(communication -> communication.customerId().equals(customerId))
                .toList();
    }
}
