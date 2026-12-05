
package ru.hookahrental.repository.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.AdditionalService;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAdditionalServiceRepositoryTest {

    private InMemoryAdditionalServiceRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAdditionalServiceRepository();
    }

    @Test
    void saveShouldStoreService() {
        AdditionalService service = new AdditionalService(
                "Доставка",
                "Доставка кальяна на дом",
                new BigDecimal("300")
        );

        AdditionalService saved = repository.save(service);

        assertSame(service, saved);
        assertTrue(repository.findById(service.getId()).isPresent());
    }

    @Test
    void findByIdShouldReturnEmptyWhenServiceNotFound() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllShouldReturnAllServices() {
        repository.save(new AdditionalService(
                "Доставка",
                "Доставка на дом",
                new BigDecimal("300")
        ));

        repository.save(new AdditionalService(
                "Установка",
                "Установка кальяна",
                new BigDecimal("200")
        ));

        List<AdditionalService> services = repository.findAll();

        assertEquals(2, services.size());
    }

    @Test
    void findAllShouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdShouldRemoveService() {
        AdditionalService service = new AdditionalService(
                "Доставка",
                "Доставка на дом",
                new BigDecimal("300")
        );

        repository.save(service);
        repository.deleteById(service.getId());

        assertTrue(repository.findById(service.getId()).isEmpty());
    }

    @Test
    void saveShouldThrowExceptionWhenServiceIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }
}
