package ru.hookahrental;

import ru.hookahrental.repository.jdbc.DatabaseInitializer;
import ru.hookahrental.cli.ConsoleApp;
import ru.hookahrental.repository.jdbc.JdbcAdditionalServiceRepository;
import ru.hookahrental.repository.jdbc.JdbcCustomerRepository;
import ru.hookahrental.repository.jdbc.JdbcHookahRepository;
import ru.hookahrental.repository.jdbc.JdbcOrderRepository;
import ru.hookahrental.repository.jdbc.JdbcTobaccoRepository;
import ru.hookahrental.service.CatalogService;
import ru.hookahrental.service.CustomerService;
import ru.hookahrental.service.OrderService;

public class Main {

    public static void main(String[] args) {

        System.setProperty("file.encoding", "UTF-8");

        DatabaseInitializer.initialize();

        JdbcCustomerRepository customerRepository =
                new JdbcCustomerRepository();

        JdbcHookahRepository hookahRepository =
                new JdbcHookahRepository();

        JdbcTobaccoRepository tobaccoRepository =
                new JdbcTobaccoRepository();

        JdbcAdditionalServiceRepository additionalServiceRepository =
                new JdbcAdditionalServiceRepository();

        JdbcOrderRepository orderRepository =
                new JdbcOrderRepository();

        CustomerService customerService =
                new CustomerService(customerRepository);

        CatalogService catalogService = new CatalogService(
                hookahRepository,
                tobaccoRepository,
                additionalServiceRepository
        );

        OrderService orderService =
                new OrderService(orderRepository, hookahRepository);

        ConsoleApp consoleApp =
                new ConsoleApp(customerService, catalogService, orderService);

        consoleApp.start();
    }
}
