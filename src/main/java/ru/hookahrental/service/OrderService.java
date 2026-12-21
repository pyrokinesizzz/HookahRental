package ru.hookahrental.service;

import ru.hookahrental.domain.*;
import ru.hookahrental.exception.ResourceNotFoundException;
import ru.hookahrental.repository.OrderRepository;
import ru.hookahrental.repository.HookahRepository;
import ru.hookahrental.repository.jdbc.JdbcOrderRepository;
import ru.hookahrental.repository.jdbc.JdbcHookahRepository;
import ru.hookahrental.repository.jdbc.JdbcTransactionManager;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class OrderService {

    private final OrderRepository orderRepository;
    private final HookahRepository hookahRepository;

    private final JdbcTransactionManager transactionManager =
            new JdbcTransactionManager();

    public OrderService(
            OrderRepository orderRepository,
            HookahRepository hookahRepository) {

        if (orderRepository == null || hookahRepository == null) {
            throw new IllegalArgumentException(
                    "Репозитории не могут быть null");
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

        if (customer == null) {
            throw new IllegalArgumentException("Клиент не может быть null");
        }
        if (hookah == null) {
            throw new IllegalArgumentException("Кальян не может быть null");
        }
        if (address == null) {
            throw new IllegalArgumentException("Адрес не может быть null");
        }
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Даты аренды не могут быть null");
        }
        if (!endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                    "Дата окончания аренды должна быть позже даты начала");
        }

        Hookah savedHookah = hookahRepository.findById(hookah.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Кальян не найден"));

        Order order = new Order(
                customer,
                savedHookah,
                tobaccos,
                address,
                additionalServices,
                startDate,
                endDate
        );

        if (orderRepository instanceof JdbcOrderRepository jdbcOrderRepository
                && hookahRepository instanceof JdbcHookahRepository jdbcHookahRepository) {

            return transactionManager.execute(connection -> {

                boolean reserved = jdbcHookahRepository.reserve(
                        connection,
                        savedHookah.getId()
                );

                if (!reserved) {
                    throw new IllegalStateException("Кальян уже занят");
                }

                savedHookah.setAvailable(false);

                return jdbcOrderRepository.save(connection, order);
            });
        }

        if (!hookahRepository.reserve(savedHookah.getId())) {
            throw new IllegalStateException("Кальян уже занят");
        }

        savedHookah.setAvailable(false);

        try {
            return orderRepository.save(order);
        } catch (RuntimeException e) {
            try {
                hookahRepository.release(savedHookah.getId());
                savedHookah.setAvailable(true);
            } catch (RuntimeException releaseError) {
                e.addSuppressed(releaseError);
            }

            throw e;
        }
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order findOrderById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException(
                    "ID заказа не может быть null");
        }

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Заказ не найден"));
    }

    public List<Order> getOrdersByCustomer(UUID customerId) {
        if (customerId == null) {
            throw new IllegalArgumentException(
                    "ID клиента не может быть null");
        }

        return orderRepository.findByCustomerId(customerId);
    }

    public void cancelOrder(UUID orderId) {

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "ID заказа не может быть null");
        }

        if (orderRepository instanceof JdbcOrderRepository jdbcOrderRepository
                && hookahRepository instanceof JdbcHookahRepository jdbcHookahRepository) {

            transactionManager.execute(connection -> {

                Order order = jdbcOrderRepository
                        .findByIdForUpdate(connection, orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Заказ не найден"));

                if (order.getStatus() == OrderStatus.CANCELLED) {
                    throw new IllegalStateException("Заказ уже отменён");
                }

                if (order.getStatus() == OrderStatus.COMPLETED) {
                    throw new IllegalStateException(
                            "Завершённый заказ нельзя отменить");
                }

                jdbcHookahRepository.release(
                        connection,
                        order.getHookah().getId()
                );

                order.getHookah().setAvailable(true);
                order.setStatus(OrderStatus.CANCELLED);

                jdbcOrderRepository.save(connection, order);

                return null;
            });

            return;
        }

        Order order = findOrderById(orderId);

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Заказ уже отменён");
        }

        if (order.getStatus() == OrderStatus.COMPLETED) {
            throw new IllegalStateException(
                    "Завершённый заказ нельзя отменить");
        }

        OrderStatus previousStatus = order.getStatus();
        Hookah hookah = order.getHookah();

        hookahRepository.release(hookah.getId());
        hookah.setAvailable(true);
        order.setStatus(OrderStatus.CANCELLED);

        try {
            orderRepository.save(order);
        } catch (RuntimeException e) {

            order.setStatus(previousStatus);
            hookah.setAvailable(false);

            try {
                if (!hookahRepository.reserve(hookah.getId())) {
                    throw new IllegalStateException(
                            "Не удалось повторно зарезервировать кальян");
                }
            } catch (RuntimeException reserveError) {
                e.addSuppressed(reserveError);
            }

            throw e;
        }
    }

    public void completeOrder(UUID orderId) {

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "ID заказа не может быть null");
        }

        if (orderRepository instanceof JdbcOrderRepository jdbcOrderRepository
                && hookahRepository instanceof JdbcHookahRepository jdbcHookahRepository) {

            transactionManager.execute(connection -> {

                Order order = jdbcOrderRepository
                        .findByIdForUpdate(connection, orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Заказ не найден"));

                if (order.getStatus() != OrderStatus.CONFIRMED) {
                    throw new IllegalStateException(
                            "Завершить можно только подтверждённый заказ");
                }

                jdbcHookahRepository.release(
                        connection,
                        order.getHookah().getId()
                );

                order.getHookah().setAvailable(true);
                order.setStatus(OrderStatus.COMPLETED);

                jdbcOrderRepository.save(connection, order);

                return null;
            });

            return;
        }

        Order order = findOrderById(orderId);

        if (order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Завершить можно только подтверждённый заказ");
        }

        Hookah hookah = order.getHookah();

        hookahRepository.release(hookah.getId());
        hookah.setAvailable(true);
        order.setStatus(OrderStatus.COMPLETED);

        try {
            orderRepository.save(order);
        } catch (RuntimeException e) {

            order.setStatus(OrderStatus.CONFIRMED);
            hookah.setAvailable(false);

            try {
                if (!hookahRepository.reserve(hookah.getId())) {
                    throw new IllegalStateException(
                            "Не удалось повторно зарезервировать кальян");
                }
            } catch (RuntimeException reserveError) {
                e.addSuppressed(reserveError);
            }

            throw e;
        }
    }

    public void confirmOrder(UUID orderId) {

        if (orderId == null) {
            throw new IllegalArgumentException(
                    "ID заказа не может быть null");
        }

        if (orderRepository instanceof JdbcOrderRepository jdbcOrderRepository
                && hookahRepository instanceof JdbcHookahRepository) {

            transactionManager.execute(connection -> {

                Order order = jdbcOrderRepository
                        .findByIdForUpdate(connection, orderId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Заказ не найден"));

                if (order.getStatus() != OrderStatus.NEW) {
                    throw new IllegalStateException(
                            "Подтвердить можно только новый заказ");
                }

                order.setStatus(OrderStatus.CONFIRMED);

                jdbcOrderRepository.save(connection, order);

                return null;
            });

            return;
        }

        Order order = findOrderById(orderId);

        if (order.getStatus() != OrderStatus.NEW) {
            throw new IllegalStateException(
                    "Подтвердить можно только новый заказ");
        }

        order.setStatus(OrderStatus.CONFIRMED);
        orderRepository.save(order);
    }
}
