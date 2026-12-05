package ru.hookahrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ru.hookahrental.domain.*;
import ru.hookahrental.repository.memory.InMemoryHookahRepository;
import ru.hookahrental.repository.memory.InMemoryOrderRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrderServiceTest {

    private OrderService orderService;
    private InMemoryHookahRepository hookahRepository;
    private InMemoryOrderRepository orderRepository;

    private Customer customer;
    private Hookah hookah;
    private Address address;

    @BeforeEach
    void setUp() {
        hookahRepository = new InMemoryHookahRepository();
        orderRepository = new InMemoryOrderRepository();

        orderService = new OrderService(
                orderRepository,
                hookahRepository
        );

        customer = new Customer("Иван Иванов", "+79991234567");

        hookah = new Hookah(
                "Alpha",
                "Кальян для аренды",
                new BigDecimal("1500")
        );

        address = new Address(
                "Москва",
                "Ленина",
                "10",
                "5"
        );

        hookahRepository.save(hookah);
    }

    private Order createTestOrder() {
        return orderService.createOrder(
                customer,
                hookah,
                List.of(),
                address,
                List.of(),
                LocalDateTime.of(2026, 12, 1, 14, 0),
                LocalDateTime.of(2026, 12, 2, 14, 0)
        );
    }

    @Test
    void createOrderShouldSaveOrderAndMakeHookahUnavailable() {
        Order order = createTestOrder();

        assertNotNull(order);
        assertEquals(OrderStatus.NEW, order.getStatus());
        assertFalse(hookah.isAvailable());

        assertTrue(
                orderRepository.findById(order.getId()).isPresent()
        );
    }

    @Test
    void createOrderShouldThrowExceptionWhenHookahIsAlreadyOccupied() {
        createTestOrder();

        assertThrows(
                IllegalStateException.class,
                this::createTestOrder
        );
    }

    @Test
    void confirmOrderShouldChangeStatusToConfirmed() {
        Order order = createTestOrder();

        orderService.confirmOrder(order.getId());

        assertEquals(
                OrderStatus.CONFIRMED,
                order.getStatus()
        );
    }

    @Test
    void cancelOrderShouldChangeStatusAndMakeHookahAvailable() {
        Order order = createTestOrder();

        orderService.cancelOrder(order.getId());

        assertEquals(
                OrderStatus.CANCELLED,
                order.getStatus()
        );

        assertTrue(hookah.isAvailable());
    }

    @Test
    void completeOrderShouldChangeStatusAndMakeHookahAvailable() {
        Order order = createTestOrder();

        orderService.confirmOrder(order.getId());
        orderService.completeOrder(order.getId());

        assertEquals(
                OrderStatus.COMPLETED,
                order.getStatus()
        );

        assertTrue(hookah.isAvailable());
    }

    @Test
    void completeOrderShouldThrowExceptionWhenOrderIsNotConfirmed() {
        Order order = createTestOrder();

        assertThrows(
                IllegalStateException.class,
                () -> orderService.completeOrder(order.getId())
        );
    }

    @Test
    void cancelOrderShouldThrowExceptionWhenOrderIsAlreadyCompleted() {
        Order order = createTestOrder();

        orderService.confirmOrder(order.getId());
        orderService.completeOrder(order.getId());

        assertThrows(
                IllegalStateException.class,
                () -> orderService.cancelOrder(order.getId())
        );
    }
}
