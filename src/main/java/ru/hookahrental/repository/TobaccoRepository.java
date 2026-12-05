package ru.hookahrental.repository;

import ru.hookahrental.domain.Tobacco;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TobaccoRepository {

    Tobacco save(Tobacco tobacco);

    Optional<Tobacco> findById(UUID id);

    List<Tobacco> findAll();

    void deleteById(UUID id);
}
