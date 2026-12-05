package ru.hookahrental.repository.memory;

import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.repository.TobaccoRepository;

import java.util.*;

public class InMemoryTobaccoRepository implements TobaccoRepository {

    private final Map<UUID, Tobacco> tobaccos = new HashMap<>();

    @Override
    public Tobacco save(Tobacco tobacco) {
        if (tobacco == null) {
            throw new IllegalArgumentException("Табак не может быть null");
        }

        tobaccos.put(tobacco.getId(), tobacco);
        return tobacco;
    }

    @Override
    public Optional<Tobacco> findById(UUID id) {
        return Optional.ofNullable(tobaccos.get(id));
    }

    @Override
    public List<Tobacco> findAll() {
        return new ArrayList<>(tobaccos.values());
    }

    @Override
    public void deleteById(UUID id) {
        tobaccos.remove(id);
    }
}
