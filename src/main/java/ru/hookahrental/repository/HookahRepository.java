
package ru.hookahrental.repository;

import ru.hookahrental.domain.Hookah;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HookahRepository {

    Hookah save(Hookah hookah);

    Optional<Hookah> findById(UUID id);

    List<Hookah> findAll();

    List<Hookah> findAvailable();

    boolean reserve(UUID id);

    void release(UUID id);

    void deleteById(UUID id);
}
