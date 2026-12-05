package ru.hookahrental.repository.memory;

import ru.hookahrental.domain.Hookah;
import ru.hookahrental.repository.HookahRepository;

import java.util.*;

public class InMemoryHookahRepository implements HookahRepository {

    private final Map<UUID, Hookah> hookahs = new HashMap<>();

    @Override
    public Hookah save(Hookah hookah) {
        if (hookah == null) {
            throw new IllegalArgumentException("Кальян не может быть null");
        }

        hookahs.put(hookah.getId(), hookah);
        return hookah;
    }

    @Override
    public Optional<Hookah> findById(UUID id) {
        return Optional.ofNullable(hookahs.get(id));
    }

    @Override
    public List<Hookah> findAll() {
        return new ArrayList<>(hookahs.values());
    }

    @Override
    public List<Hookah> findAvailable() {
        return hookahs.values().stream()
                .filter(Hookah::isAvailable)
                .toList();
    }

    @Override
    public void deleteById(UUID id) {
        hookahs.remove(id);
    }
}
