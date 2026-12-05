package ru.hookahrental.repository;

import ru.hookahrental.domain.AdditionalService;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AdditionalServiceRepository {

    AdditionalService save(AdditionalService service);

    Optional<AdditionalService> findById(UUID id);

    List<AdditionalService> findAll();

    void deleteById(UUID id);
}
