package ru.hookahrental.service;

import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.domain.Hookah;
import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.repository.AdditionalServiceRepository;
import ru.hookahrental.repository.HookahRepository;
import ru.hookahrental.repository.TobaccoRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class CatalogService {

    private final HookahRepository hookahRepository;
    private final TobaccoRepository tobaccoRepository;
    private final AdditionalServiceRepository additionalServiceRepository;

    public CatalogService(
            HookahRepository hookahRepository,
            TobaccoRepository tobaccoRepository,
            AdditionalServiceRepository additionalServiceRepository) {

        if (hookahRepository == null || tobaccoRepository == null
                || additionalServiceRepository == null) {
            throw new IllegalArgumentException("Репозитории не могут быть null");
        }

        this.hookahRepository = hookahRepository;
        this.tobaccoRepository = tobaccoRepository;
        this.additionalServiceRepository = additionalServiceRepository;
    }

    // Добавление кальяна
    public Hookah addHookah(String name, String description, BigDecimal price) {
        Hookah hookah = new Hookah(name, description, price);
        return hookahRepository.save(hookah);
    }

    // Добавление табака
    public Tobacco addTobacco(String brand, String flavor,
                              int weight, BigDecimal price) {
        Tobacco tobacco = new Tobacco(brand, flavor, weight, price);
        return tobaccoRepository.save(tobacco);
    }

    // Добавление дополнительной услуги
    public AdditionalService addAdditionalService(
            String name, String description, BigDecimal price) {
        AdditionalService service =
                new AdditionalService(name, description, price);

        return additionalServiceRepository.save(service);
    }

    // Получение всех кальянов
    public List<Hookah> getAllHookahs() {
        return hookahRepository.findAll();
    }

    // Получение свободных кальянов
    public List<Hookah> getAvailableHookahs() {
        return hookahRepository.findAvailable();
    }

    // Получение всех табаков
    public List<Tobacco> getAllTobaccos() {
        return tobaccoRepository.findAll();
    }

    // Получение всех дополнительных услуг
    public List<AdditionalService> getAllAdditionalServices() {
        return additionalServiceRepository.findAll();
    }

    // Поиск кальяна по ID
    public Hookah findHookahById(UUID id) {
        return hookahRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Кальян не найден"));
    }

    // Поиск табака по ID
    public Tobacco findTobaccoById(UUID id) {
        return tobaccoRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Табак не найден"));
    }

    // Поиск дополнительной услуги по ID
    public AdditionalService findAdditionalServiceById(UUID id) {
        return additionalServiceRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Услуга не найдена"));
    }
}
