
package ru.hookahrental.repository.memory;

import ru.hookahrental.domain.Hookah;
import ru.hookahrental.repository.HookahRepository;

import java.util.*;

public class InMemoryHookahRepository implements HookahRepository {

    private final Map<UUID, Hookah> hookahs = new HashMap<>();

    @Override
    public synchronized Hookah save(Hookah hookah) {
        if (hookah == null) {
            throw new IllegalArgumentException("Кальян не может быть null");
        }

        hookahs.put(hookah.getId(), hookah);
        return hookah;
    }

    @Override
    public synchronized Optional<Hookah> findById(UUID id) {
        return Optional.ofNullable(hookahs.get(id));
    }

    @Override
    public synchronized List<Hookah> findAll() {
        return new ArrayList<>(hookahs.values());
    }

    @Override
    public synchronized List<Hookah> findAvailable() {
        return hookahs.values().stream()
                .filter(Hookah::isAvailable)
                .toList();
    }

    @Override
    public synchronized boolean reserve(UUID id) {
        Hookah hookah = hookahs.get(id);

        if (hookah == null || !hookah.isAvailable()) {
            return false;
        }

        hookah.setAvailable(false);
        return true;
    }

    @Override
    public synchronized void release(UUID id) {
        Hookah hookah = hookahs.get(id);

        if (hookah != null) {
            hookah.setAvailable(true);
        }
    }

    @Override
    public synchronized void deleteById(UUID id) {
        hookahs.remove(id);
    }
}
