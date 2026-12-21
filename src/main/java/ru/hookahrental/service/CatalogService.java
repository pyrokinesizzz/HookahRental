package ru.hookahrental.service;

import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.domain.Hookah;
import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.exception.ResourceNotFoundException;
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

        if (hookahRepository == null
                || tobaccoRepository == null
                || additionalServiceRepository == null) {

            throw new IllegalArgumentException(
                    "Репозитории не могут быть null");
        }

        this.hookahRepository = hookahRepository;
        this.tobaccoRepository = tobaccoRepository;
        this.additionalServiceRepository = additionalServiceRepository;
    }

    public Hookah addHookah(
            String name,
            String description,
            BigDecimal price) {

        Hookah hookah = new Hookah(name, description, price);
        return hookahRepository.save(hookah);
    }

    public Tobacco addTobacco(
            String brand,
            String flavor,
            int weight,
            BigDecimal price) {

        Tobacco tobacco = new Tobacco(brand, flavor, weight, price);
        return tobaccoRepository.save(tobacco);
    }

    public AdditionalService addAdditionalService(
            String name,
            String description,
            BigDecimal price) {

        AdditionalService service =
                new AdditionalService(name, description, price);

        return additionalServiceRepository.save(service);
    }

    public List<Hookah> getAllHookahs() {
        return hookahRepository.findAll();
    }

    public List<Hookah> getAvailableHookahs() {
        return hookahRepository.findAvailable();
    }

    public List<Tobacco> getAllTobaccos() {
        return tobaccoRepository.findAll();
    }

    public List<AdditionalService> getAllAdditionalServices() {
        return additionalServiceRepository.findAll();
    }

    public Hookah findHookahById(UUID id) {
        return hookahRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Кальян не найден"));
    }

    public Tobacco findTobaccoById(UUID id) {
        return tobaccoRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Табак не найден"));
    }

    public AdditionalService findAdditionalServiceById(UUID id) {
        return additionalServiceRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Услуга не найдена"));
    }
}