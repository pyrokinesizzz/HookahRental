package ru.hookahrental.cli;

import ru.hookahrental.domain.*;
import ru.hookahrental.service.CatalogService;
import ru.hookahrental.service.CustomerService;
import ru.hookahrental.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.function.Function;

public class ConsoleApp {

    private final CustomerService customerService;
    private final CatalogService catalogService;
    private final OrderService orderService;
    private final Scanner scanner;

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public ConsoleApp(
            CustomerService customerService,
            CatalogService catalogService,
            OrderService orderService) {

        this.customerService = customerService;
        this.catalogService = catalogService;
        this.orderService = orderService;
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        boolean running = true;

        System.out.println("================================");
        System.out.println("     СИСТЕМА АРЕНДЫ КАЛЬЯНОВ");
        System.out.println("================================");

        while (running) {
            printMenu();

            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" -> createCustomer();
                    case "2" -> addHookah();
                    case "3" -> addTobacco();
                    case "4" -> addAdditionalService();
                    case "5" -> showCatalog();
                    case "6" -> showCustomers();
                    case "7" -> showOrders();
                    case "8" -> createOrder();
                    case "9" -> confirmOrder();
                    case "10" -> cancelOrder();
                    case "11" -> completeOrder();
                    case "0" -> {
                        running = false;
                        System.out.println("Работа программы завершена.");
                    }
                    default -> System.out.println("Неверный пункт меню.");
                }

                if (running) {
                    waitForEnter();
                }

            } catch (RuntimeException e) {
                System.out.println("Ошибка: " + e.getMessage());
                waitForEnter();
            }
        }
    }

    private void printMenu() {
        System.out.println("\n========== ГЛАВНОЕ МЕНЮ ==========");
        System.out.println("1. Добавить клиента");
        System.out.println("2. Добавить кальян");
        System.out.println("3. Добавить табак");
        System.out.println("4. Добавить дополнительную услугу");
        System.out.println("5. Просмотреть каталог");
        System.out.println("6. Просмотреть клиентов");
        System.out.println("7. Просмотреть заказы");
        System.out.println("8. Оформить заказ");
        System.out.println("9. Подтвердить заказ");
        System.out.println("10. Отменить заказ");
        System.out.println("11. Завершить аренду");
        System.out.println("0. Выход");
        System.out.print("Выберите действие: ");
    }

    private void createCustomer() {
        System.out.println("\n--- Добавление клиента ---");

        System.out.print("Имя: ");
        String name = scanner.nextLine();

        System.out.print("Телефон: ");
        String phone = scanner.nextLine();

        Customer customer =
                customerService.createCustomer(name, phone);

        System.out.println("Клиент успешно добавлен:");
        System.out.println(customer);
    }

    private void addHookah() {
        System.out.println("\n--- Добавление кальяна ---");

        System.out.print("Название: ");
        String name = scanner.nextLine();

        System.out.print("Описание: ");
        String description = scanner.nextLine();

        System.out.print("Цена аренды: ");
        BigDecimal price = new BigDecimal(scanner.nextLine());

        Hookah hookah =
                catalogService.addHookah(name, description, price);

        System.out.println("Кальян успешно добавлен:");
        System.out.println(hookah);
    }

    private void addTobacco() {
        System.out.println("\n--- Добавление табака ---");

        System.out.print("Бренд: ");
        String brand = scanner.nextLine();

        System.out.print("Вкус: ");
        String flavor = scanner.nextLine();

        System.out.print("Вес (граммы): ");
        int weight = Integer.parseInt(scanner.nextLine());

        System.out.print("Цена: ");
        BigDecimal price = new BigDecimal(scanner.nextLine());

        Tobacco tobacco =
                catalogService.addTobacco(
                        brand, flavor, weight, price
                );

        System.out.println("Табак успешно добавлен:");
        System.out.println(tobacco);
    }

    private void addAdditionalService() {
        System.out.println("\n--- Добавление услуги ---");

        System.out.print("Название: ");
        String name = scanner.nextLine();

        System.out.print("Описание: ");
        String description = scanner.nextLine();

        System.out.print("Цена: ");
        BigDecimal price = new BigDecimal(scanner.nextLine());

        AdditionalService service =
                catalogService.addAdditionalService(
                        name, description, price
                );

        System.out.println("Услуга успешно добавлена:");
        System.out.println(service);
    }

    private void showCatalog() {
        System.out.println("\n========== КАТАЛОГ ==========");

        System.out.println("\nКальяны:");
        catalogService.getAllHookahs().forEach(System.out::println);

        System.out.println("\nТабаки:");
        catalogService.getAllTobaccos().forEach(System.out::println);

        System.out.println("\nДополнительные услуги:");
        catalogService.getAllAdditionalServices()
                .forEach(System.out::println);
    }

    private void showCustomers() {
        System.out.println("\n========== КЛИЕНТЫ ==========");

        List<Customer> customers = customerService.getAllCustomers();

        if (customers.isEmpty()) {
            System.out.println("Клиентов пока нет.");
            return;
        }

        customers.forEach(System.out::println);
    }

    private void showOrders() {
        System.out.println("\n========== ЗАКАЗЫ ==========");

        List<Order> orders = orderService.getAllOrders();

        if (orders.isEmpty()) {
            System.out.println("Заказов пока нет.");
            return;
        }

        orders.forEach(System.out::println);
    }

    private void createOrder() {
        System.out.println("\n========== ОФОРМЛЕНИЕ ЗАКАЗА ==========");

        List<Customer> customers = customerService.getAllCustomers();

        Customer customer = chooseOne(
                customers,
                "Выберите клиента:",
                Customer::toString
        );

        List<Hookah> hookahs = catalogService.getAvailableHookahs();

        Hookah hookah = chooseOne(
                hookahs,
                "Выберите свободный кальян:",
                Hookah::toString
        );

        List<Tobacco> tobaccos = catalogService.getAllTobaccos();

        List<Tobacco> selectedTobaccos = chooseMultiple(
                tobaccos,
                "Выберите табаки (номера через запятую, 0 — без табака):",
                Tobacco::toString
        );

        List<AdditionalService> services =
                catalogService.getAllAdditionalServices();

        List<AdditionalService> selectedServices = chooseMultiple(
                services,
                "Выберите дополнительные услуги (0 — без услуг):",
                AdditionalService::toString
        );

        System.out.println("\n--- Адрес доставки ---");

        System.out.print("Город: ");
        String city = scanner.nextLine();

        System.out.print("Улица: ");
        String street = scanner.nextLine();

        System.out.print("Дом: ");
        String house = scanner.nextLine();

        System.out.print("Квартира (если нет, оставьте пустым): ");
        String apartment = scanner.nextLine();

        Address address = new Address(city, street, house, apartment);

        System.out.println("\n--- Время аренды ---");
        System.out.println("Формат: дд.мм.гггг чч:мм");

        System.out.print("Дата и время начала: ");
        LocalDateTime startDate =
                LocalDateTime.parse(scanner.nextLine(), DATE_FORMATTER);

        System.out.print("Дата и время окончания: ");
        LocalDateTime endDate =
                LocalDateTime.parse(scanner.nextLine(), DATE_FORMATTER);

        Order order = orderService.createOrder(
                customer,
                hookah,
                selectedTobaccos,
                address,
                selectedServices,
                startDate,
                endDate
        );

        System.out.println("\nЗаказ успешно оформлен!");
        System.out.println(order);
        System.out.println("Итоговая стоимость: "
                + order.calculateTotalPrice());
    }

    private void confirmOrder() {
        System.out.println("\n--- Подтверждение заказа ---");

        Order order = chooseOrder();

        orderService.confirmOrder(order.getId());

        System.out.println("Заказ успешно подтвержден.");
    }

    private void cancelOrder() {
        System.out.println("\n--- Отмена заказа ---");

        Order order = chooseOrder();

        orderService.cancelOrder(order.getId());

        System.out.println("Заказ успешно отменен.");
    }

    private void completeOrder() {
        System.out.println("\n--- Завершение аренды ---");

        Order order = chooseOrder();

        orderService.completeOrder(order.getId());

        System.out.println("Аренда успешно завершена.");
    }

    private Order chooseOrder() {
        List<Order> orders = orderService.getAllOrders();

        return chooseOne(
                orders,
                "Выберите заказ:",
                Order::toString
        );
    }

    private <T> T chooseOne(
            List<T> items,
            String message,
            Function<T, String> formatter) {

        if (items.isEmpty()) {
            throw new IllegalStateException(
                    "Список пуст. Сначала добавьте необходимые данные."
            );
        }

        System.out.println("\n" + message);

        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + formatter.apply(items.get(i)));
        }

        System.out.print("Введите номер: ");

        int number = Integer.parseInt(scanner.nextLine());

        if (number < 1 || number > items.size()) {
            throw new IllegalArgumentException("Неверный номер.");
        }

        return items.get(number - 1);
    }

    private <T> List<T> chooseMultiple(
            List<T> items,
            String message,
            Function<T, String> formatter) {

        List<T> selected = new ArrayList<>();

        if (items.isEmpty()) {
            System.out.println("Список пуст. Пропускаем выбор.");
            return selected;
        }

        System.out.println();

        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + formatter.apply(items.get(i)));
        }

        System.out.println(message);

        String input = scanner.nextLine().trim();

        if (input.equals("0")) {
            return selected;
        }

        Set<Integer> numbers = new LinkedHashSet<>();

        for (String value : input.split(",")) {
            int number = Integer.parseInt(value.trim());

            if (number < 1 || number > items.size()) {
                throw new IllegalArgumentException(
                        "Неверный номер: " + number
                );
            }

            numbers.add(number);
        }

        for (int number : numbers) {
            selected.add(items.get(number - 1));
        }

        return selected;
    }

    private void waitForEnter() {
        System.out.println("\nНажмите Enter, чтобы вернуться в меню...");
        scanner.nextLine();
    }
}
