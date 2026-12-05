package ru.hookahrental.repository.memory;

import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.repository.AdditionalServiceRepository;

import java.util.*;

public class InMemoryAdditionalServiceRepository
        implements AdditionalServiceRepository {

    private final Map<UUID, AdditionalService> services = new HashMap<>();

    @Override
    public AdditionalService save(AdditionalService service) {
        if (service == null) {
            throw new IllegalArgumentException("Service cannot be null");
        }

        services.put(service.getId(), service);
        return service;
    }

    @Override
    public Optional<AdditionalService> findById(UUID id) {
        return Optional.ofNullable(services.get(id));
    }

    @Override
    public List<AdditionalService> findAll() {
        return new ArrayList<>(services.values());
    }

    @Override
    public void deleteById(UUID id) {
        services.remove(id);
    }
}
