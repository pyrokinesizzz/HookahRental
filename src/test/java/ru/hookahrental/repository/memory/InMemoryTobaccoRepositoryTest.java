package ru.hookahrental.repository.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.Tobacco;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryTobaccoRepositoryTest {

    private InMemoryTobaccoRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTobaccoRepository();
    }

    @Test
    void saveShouldStoreTobacco() {
        Tobacco tobacco = new Tobacco(
                "Darkside",
                "Supernova",
                25,
                new BigDecimal("500")
        );

        Tobacco saved = repository.save(tobacco);

        assertSame(tobacco, saved);
        assertTrue(repository.findById(tobacco.getId()).isPresent());
    }

    @Test
    void findByIdShouldReturnEmptyWhenTobaccoNotFound() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllShouldReturnAllTobaccos() {
        repository.save(new Tobacco(
                "Darkside", "Supernova", 25, new BigDecimal("500")
        ));

        repository.save(new Tobacco(
                "MustHave", "Pinkman", 25, new BigDecimal("450")
        ));

        List<Tobacco> tobaccos = repository.findAll();

        assertEquals(2, tobaccos.size());
    }

    @Test
    void findAllShouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdShouldRemoveTobacco() {
        Tobacco tobacco = new Tobacco(
                "Darkside",
                "Supernova",
                25,
                new BigDecimal("500")
        );

        repository.save(tobacco);
        repository.deleteById(tobacco.getId());

        assertTrue(repository.findById(tobacco.getId()).isEmpty());
    }

    @Test
    void saveShouldThrowExceptionWhenTobaccoIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }
}
