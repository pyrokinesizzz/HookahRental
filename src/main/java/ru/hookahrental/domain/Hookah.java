package ru.hookahrental.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class Hookah {
    private final UUID id;
    private final String name;
    private final String description;
    private final BigDecimal rentalPrice;
    private boolean available;

    public Hookah(String name, String description, BigDecimal rentalPrice) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (rentalPrice == null || rentalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rental price must be positive");
        }

        this.id = UUID.randomUUID();
        this.name = name;
        this.description = description;
        this.rentalPrice = rentalPrice;
        this.available = true;
    }

    public Hookah(UUID id, String name, String description, BigDecimal rentalPrice, boolean available) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (rentalPrice == null || rentalPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Rental price must be positive");
        }

        this.id = id;
        this.name = name;
        this.description = description;
        this.rentalPrice = rentalPrice;
        this.available = available;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getRentalPrice() {
        return rentalPrice;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "Hookah{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", rentalPrice=" + rentalPrice +
                ", available=" + available +
                '}';
    }
}
