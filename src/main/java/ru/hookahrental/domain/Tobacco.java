package ru.hookahrental.domain;

import java.math.BigDecimal;
import java.util.UUID;

public class Tobacco {
    private final UUID id;
    private final String brand;
    private final String flavor;
    private final int weight;
    private final BigDecimal price;

    public Tobacco(String brand, String flavor, int weight, BigDecimal price) {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty");
        }
        if (flavor == null || flavor.isBlank()) {
            throw new IllegalArgumentException("Flavor cannot be empty");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }

        this.id = UUID.randomUUID();
        this.brand = brand;
        this.flavor = flavor;
        this.weight = weight;
        this.price = price;
    }

    public Tobacco(UUID id, String brand, String flavor, int weight, BigDecimal price) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Brand cannot be empty");
        }
        if (flavor == null || flavor.isBlank()) {
            throw new IllegalArgumentException("Flavor cannot be empty");
        }
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be positive");
        }

        this.id = id;
        this.brand = brand;
        this.flavor = flavor;
        this.weight = weight;
        this.price = price;
    }

    public UUID getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getFlavor() {
        return flavor;
    }

    public int getWeight() {
        return weight;
    }

    public BigDecimal getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return "Tobacco{" +
                "id=" + id +
                ", brand='" + brand + '\'' +
                ", flavor='" + flavor + '\'' +
                ", weight=" + weight +
                ", price=" + price +
                '}';
    }
}
