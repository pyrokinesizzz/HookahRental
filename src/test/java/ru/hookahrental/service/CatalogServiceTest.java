package ru.hookahrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.domain.Hookah;
import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.repository.memory.InMemoryAdditionalServiceRepository;
import ru.hookahrental.repository.memory.InMemoryHookahRepository;
import ru.hookahrental.repository.memory.InMemoryTobaccoRepository;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CatalogServiceTest {

    private CatalogService catalogService;
    private InMemoryHookahRepository hookahRepository;
    private InMemoryTobaccoRepository tobaccoRepository;
    private InMemoryAdditionalServiceRepository additionalServiceRepository;

    @BeforeEach
    void setUp() {
        hookahRepository = new InMemoryHookahRepository();
        tobaccoRepository = new InMemoryTobaccoRepository();
        additionalServiceRepository =
                new InMemoryAdditionalServiceRepository();

        catalogService = new CatalogService(
                hookahRepository,
                tobaccoRepository,
                additionalServiceRepository
        );
    }

    @Test
    void addHookahShouldSaveHookah() {
        Hookah hookah = catalogService.addHookah(
                "Alpha",
                "Кальян для аренды",
                new BigDecimal("1500")
        );

        assertNotNull(hookah);
        assertTrue(hookahRepository.findById(hookah.getId()).isPresent());
    }

    @Test
    void addTobaccoShouldSaveTobacco() {
        Tobacco tobacco = catalogService.addTobacco(
                "Darkside",
                "Supernova",
                25,
                new BigDecimal("500")
        );

        assertNotNull(tobacco);
        assertTrue(tobaccoRepository.findById(tobacco.getId()).isPresent());
    }

    @Test
    void addAdditionalServiceShouldSaveService() {
        AdditionalService service = catalogService.addAdditionalService(
                "Доставка",
                "Доставка кальяна на дом",
                new BigDecimal("300")
        );

        assertNotNull(service);
        assertTrue(additionalServiceRepository
                .findById(service.getId()).isPresent());
    }

    @Test
    void getAllHookahsShouldReturnAllHookahs() {
        catalogService.addHookah(
                "Alpha", "Первый кальян", new BigDecimal("1500")
        );
        catalogService.addHookah(
                "Beta", "Второй кальян", new BigDecimal("2000")
        );

        assertEquals(2, catalogService.getAllHookahs().size());
    }

    @Test
    void getAvailableHookahsShouldReturnOnlyAvailableHookahs() {
        Hookah available = catalogService.addHookah(
                "Alpha", "Свободный кальян", new BigDecimal("1500")
        );

        Hookah unavailable = catalogService.addHookah(
                "Beta", "Занятый кальян", new BigDecimal("2000")
        );

        unavailable.setAvailable(false);
        hookahRepository.save(unavailable);

        assertEquals(1, catalogService.getAvailableHookahs().size());
        assertEquals(
                available.getId(),
                catalogService.getAvailableHookahs().get(0).getId()
        );
    }

    @Test
    void getAllTobaccosShouldReturnAllTobaccos() {
        catalogService.addTobacco(
                "Darkside", "Supernova", 25, new BigDecimal("500")
        );
        catalogService.addTobacco(
                "MustHave", "Pinkman", 25, new BigDecimal("450")
        );

        assertEquals(2, catalogService.getAllTobaccos().size());
    }

    @Test
    void getAllAdditionalServicesShouldReturnAllServices() {
        catalogService.addAdditionalService(
                "Доставка", "Доставка на дом", new BigDecimal("300")
        );
        catalogService.addAdditionalService(
                "Установка", "Установка кальяна", new BigDecimal("200")
        );

        assertEquals(2, catalogService.getAllAdditionalServices().size());
    }

    @Test
    void findHookahByIdShouldReturnHookah() {
        Hookah created = catalogService.addHookah(
                "Alpha", "Кальян", new BigDecimal("1500")
        );

        Hookah found = catalogService.findHookahById(created.getId());

        assertEquals(created.getId(), found.getId());
    }

    @Test
    void findTobaccoByIdShouldReturnTobacco() {
        Tobacco created = catalogService.addTobacco(
                "Darkside", "Supernova", 25, new BigDecimal("500")
        );

        Tobacco found = catalogService.findTobaccoById(created.getId());

        assertEquals(created.getId(), found.getId());
    }

    @Test
    void findAdditionalServiceByIdShouldReturnService() {
        AdditionalService created = catalogService.addAdditionalService(
                "Доставка", "Доставка на дом", new BigDecimal("300")
        );

        AdditionalService found =
                catalogService.findAdditionalServiceById(created.getId());

        assertEquals(created.getId(), found.getId());
    }

    @Test
    void findMethodsShouldThrowExceptionWhenObjectNotFound() {
        UUID unknownId = UUID.randomUUID();

        assertAll(
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> catalogService.findHookahById(unknownId)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> catalogService.findTobaccoById(unknownId)
                ),
                () -> assertThrows(
                        IllegalArgumentException.class,
                        () -> catalogService.findAdditionalServiceById(unknownId)
                )
        );
    }
}