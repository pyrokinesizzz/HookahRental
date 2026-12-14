package ru.hookahrental.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Order {
    private final UUID id;
    private final Customer customer;
    private final Hookah hookah;
    private final List<Tobacco> tobaccos;
    private final Address address;
    private final List<AdditionalService> additionalServices;
    private final LocalDateTime startDate;
    private final LocalDateTime endDate;
    private OrderStatus status;

    public Order(
            Customer customer,
            Hookah hookah,
            List<Tobacco> tobaccos,
            Address address,
            List<AdditionalService> additionalServices,
            LocalDateTime startDate,
            LocalDateTime endDate
    ) {
        if (customer == null || hookah == null || address == null) {
            throw new IllegalArgumentException("Customer, hookah and address are required");
        }
        if (tobaccos == null || additionalServices == null) {
            throw new IllegalArgumentException("Lists cannot be null");
        }
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid rental period");
        }

        this.id = UUID.randomUUID();
        this.customer = customer;
        this.hookah = hookah;
        this.tobaccos = new ArrayList<>(tobaccos);
        this.address = address;
        this.additionalServices = new ArrayList<>(additionalServices);
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = OrderStatus.NEW;
    }

    public Order(
            UUID id,
            Customer customer,
            Hookah hookah,
            List<Tobacco> tobaccos,
            Address address,
            List<AdditionalService> additionalServices,
            LocalDateTime startDate,
            LocalDateTime endDate,
            OrderStatus status
    ) {
        if (id == null) {
            throw new IllegalArgumentException("ID cannot be null");
        }
        if (customer == null || hookah == null || address == null) {
            throw new IllegalArgumentException("Customer, hookah and address are required");
        }
        if (tobaccos == null || additionalServices == null) {
            throw new IllegalArgumentException("Lists cannot be null");
        }
        if (startDate == null || endDate == null || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException("Invalid rental period");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        this.id = id;
        this.customer = customer;
        this.hookah = hookah;
        this.tobaccos = new ArrayList<>(tobaccos);
        this.address = address;
        this.additionalServices = new ArrayList<>(additionalServices);
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Hookah getHookah() {
        return hookah;
    }

    public List<Tobacco> getTobaccos() {
        return List.copyOf(tobaccos);
    }

    public Address getAddress() {
        return address;
    }

    public List<AdditionalService> getAdditionalServices() {
        return List.copyOf(additionalServices);
    }

    public LocalDateTime getStartDate() {
        return startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }
        this.status = status;
    }

    public BigDecimal calculateTotalPrice() {
        BigDecimal total = hookah.getRentalPrice();

        for (Tobacco tobacco : tobaccos) {
            total = total.add(tobacco.getPrice());
        }
        for (AdditionalService service : additionalServices) {
            total = total.add(service.getPrice());
        }

        return total;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customer=" + customer.getName() +
                ", hookah=" + hookah.getName() +
                ", address=" + address +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                ", status=" + status +
                ", totalPrice=" + calculateTotalPrice() +
                '}';
    }
}
