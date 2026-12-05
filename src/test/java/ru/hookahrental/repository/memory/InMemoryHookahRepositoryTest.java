
package ru.hookahrental.repository.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.Hookah;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryHookahRepositoryTest {

    private InMemoryHookahRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryHookahRepository();
    }

    @Test
    void saveShouldStoreHookah() {
        Hookah hookah = new Hookah(
                "Alpha",
                "Кальян для аренды",
                new BigDecimal("1500")
        );

        Hookah saved = repository.save(hookah);

        assertSame(hookah, saved);
        assertTrue(repository.findById(hookah.getId()).isPresent());
    }

    @Test
    void findByIdShouldReturnEmptyWhenHookahNotFound() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllShouldReturnAllHookahs() {
        repository.save(new Hookah(
                "Alpha", "Первый кальян", new BigDecimal("1500")
        ));
        repository.save(new Hookah(
                "Beta", "Второй кальян", new BigDecimal("2000")
        ));

        assertEquals(2, repository.findAll().size());
    }

    @Test
    void findAvailableShouldReturnOnlyAvailableHookahs() {
        Hookah available = new Hookah(
                "Alpha", "Свободный кальян", new BigDecimal("1500")
        );

        Hookah unavailable = new Hookah(
                "Beta", "Занятый кальян", new BigDecimal("2000")
        );

        unavailable.setAvailable(false);

        repository.save(available);
        repository.save(unavailable);

        assertEquals(1, repository.findAvailable().size());
        assertEquals(
                available.getId(),
                repository.findAvailable().get(0).getId()
        );
    }

    @Test
    void findAvailableShouldReturnEmptyListWhenAllHookahsUnavailable() {
        Hookah hookah = new Hookah(
                "Alpha", "Кальян", new BigDecimal("1500")
        );

        hookah.setAvailable(false);
        repository.save(hookah);

        assertTrue(repository.findAvailable().isEmpty());
    }

    @Test
    void deleteByIdShouldRemoveHookah() {
        Hookah hookah = new Hookah(
                "Alpha", "Кальян", new BigDecimal("1500")
        );

        repository.save(hookah);
        repository.deleteById(hookah.getId());

        assertTrue(repository.findById(hookah.getId()).isEmpty());
    }

    @Test
    void saveShouldThrowExceptionWhenHookahIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }
}
