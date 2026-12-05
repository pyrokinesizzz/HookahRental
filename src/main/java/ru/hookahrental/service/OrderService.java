package ru.hookahrental.service;

import ru.hookahrental.domain.*;
import ru.hookahrental.repository.OrderRepository;
import ru.hookahrental.repository.HookahRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepository;
    private final HookahRepository hookahRepository;

    public OrderService(
            OrderRepository orderRepository,
            HookahRepository hookahRepository) {

        if (orderRepository == null || hookahRepository == null) {
            throw new IllegalArgumentException("Репозитории не могут быть null");
        }

        this.orderRepository = orderRepository;
        this.hookahRepository = hookahRepository;
    }

    public Order createOrder(
            Customer customer,
            Hookah hookah,
            List<Tobacco> tobaccos,
            Address address,
            List<AdditionalService> additionalServices,
            LocalDateTime startDate,
            LocalDateTime endDate) {

        if (hookah == null) {
            throw new IllegalArgumentException("Кальян не может быть null");
        }

        Hookah savedHookah = hookahRepository.findById(hookah.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Кальян не найден"));

        if (!savedHookah.isAvailable()) {
            throw new IllegalStateException("Кальян уже занят");
        }

        Order order = new Order(
                customer,
                savedHookah,
                tobaccos,
                address,
                additionalServices,
                startDate,
                endDate
        );

        savedHookah.setAvailable(false);
        hookahRepository.save(savedHookah);

        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order findOrderById(UUID id) {
        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Заказ не найден"));
    }

    public List<Order> getOrdersByCustomer(UUID customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public void cancelOrder(UUID orderId) {
        Order order = findOrderById(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Заказ уже отменён");
        }

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException("Завершённый заказ нельзя отменить");
        }

        order.setStatus(OrderStatus.CANCELLED);

        Hookah hookah = order.getHookah();
        hookah.setAvailable(true);

        hookahRepository.save(hookah);
        orderRepository.save(order);
    }

    public void completeOrder(UUID orderId) {
        Order order = findOrderById(orderId);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Завершить можно только подтверждённый заказ");
        }

        order.setStatus(OrderStatus.COMPLETED);

        Hookah hookah = order.getHookah();
        hookah.setAvailable(true);

        hookahRepository.save(hookah);
        orderRepository.save(order);
    }

    public void confirmOrder(UUID orderId) {
        Order order = findOrderById(orderId);

        if (order.getStatus() != OrderStatus.NEW) {
            throw new IllegalStateException(
                    "Подтвердить можно только новый заказ");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
    }
}
