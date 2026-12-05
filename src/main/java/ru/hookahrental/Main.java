//комм для ветки пр
package ru.hookahrental;

import ru.hookahrental.cli.ConsoleApp;
import ru.hookahrental.repository.memory.InMemoryAdditionalServiceRepository;
import ru.hookahrental.repository.memory.InMemoryCustomerRepository;
import ru.hookahrental.repository.memory.InMemoryHookahRepository;
import ru.hookahrental.repository.memory.InMemoryOrderRepository;
import ru.hookahrental.repository.memory.InMemoryTobaccoRepository;
import ru.hookahrental.service.CatalogService;
import ru.hookahrental.service.CustomerService;
import ru.hookahrental.service.OrderService;

public class Main {

    public static void main(String[] args) {

        System.setProperty("file.encoding", "UTF-8");

        InMemoryCustomerRepository customerRepository = new InMemoryCustomerRepository();

        InMemoryHookahRepository hookahRepository = new InMemoryHookahRepository();

        InMemoryTobaccoRepository tobaccoRepository = new InMemoryTobaccoRepository();

        InMemoryAdditionalServiceRepository additionalServiceRepository = new InMemoryAdditionalServiceRepository();

        InMemoryOrderRepository orderRepository = new InMemoryOrderRepository();

        CustomerService customerService = new CustomerService(customerRepository);

        CatalogService catalogService = new CatalogService(
                        hookahRepository,
                        tobaccoRepository,
                        additionalServiceRepository);

        OrderService orderService = new OrderService(orderRepository, hookahRepository);

        ConsoleApp consoleApp = new ConsoleApp(customerService, catalogService, orderService);

        consoleApp.start();
    }
}
