package ru.hookahrental;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.FilterDef;
import org.apache.tomcat.util.descriptor.web.FilterMap;

import ru.hookahrental.repository.jdbc.DatabaseInitializer;
import ru.hookahrental.repository.jdbc.JdbcAdditionalServiceRepository;
import ru.hookahrental.repository.jdbc.JdbcCustomerRepository;
import ru.hookahrental.repository.jdbc.JdbcHookahRepository;
import ru.hookahrental.repository.jdbc.JdbcOrderRepository;
import ru.hookahrental.repository.jdbc.JdbcTobaccoRepository;
import ru.hookahrental.repository.jdbc.JdbcUserRepository;

import ru.hookahrental.service.AuthService;
import ru.hookahrental.service.CatalogService;
import ru.hookahrental.service.CustomerService;
import ru.hookahrental.service.OrderService;

import ru.hookahrental.web.filter.AuthFilter;

import ru.hookahrental.web.servlet.AdminServlet;
import ru.hookahrental.web.servlet.IndexServlet;
import ru.hookahrental.web.servlet.HelloServlet;
import ru.hookahrental.web.servlet.CatalogServlet;
import ru.hookahrental.web.servlet.TobaccoServlet;
import ru.hookahrental.web.servlet.AdditionalServiceServlet;
import ru.hookahrental.web.servlet.CustomerServlet;
import ru.hookahrental.web.servlet.OrderServlet;
import ru.hookahrental.web.servlet.RegisterServlet;
import ru.hookahrental.web.servlet.LoginServlet;
import ru.hookahrental.web.servlet.LogoutServlet;
import ru.hookahrental.web.servlet.MeServlet;

import java.io.File;

public class WebMain {

    public static void main(String[] args) throws Exception {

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

        JdbcUserRepository userRepository =
                new JdbcUserRepository();

        CatalogService catalogService = new CatalogService(
                hookahRepository,
                tobaccoRepository,
                additionalServiceRepository
        );

        CustomerService customerService =
                new CustomerService(customerRepository);

        OrderService orderService = new OrderService(
                orderRepository,
                hookahRepository
        );

        AuthService authService = new AuthService(
                userRepository,
                customerService
        );

        Tomcat tomcat = new Tomcat();

        tomcat.setPort(8080);
        tomcat.getConnector();

        Context context = tomcat.addContext(
                "",
                new File(".").getAbsolutePath()
        );

        Tomcat.addServlet(
                context,
                "indexServlet",
                new IndexServlet()
        );

        context.addServletMappingDecoded("/", "indexServlet");
        context.addServletMappingDecoded("/index.html", "indexServlet");
        context.addServletMappingDecoded("/css/*", "indexServlet");
        context.addServletMappingDecoded("/js/*", "indexServlet");

        Tomcat.addServlet(
                context,
                "adminServlet",
                new AdminServlet()
        );

        context.addServletMappingDecoded(
                "/admin",
                "adminServlet"
        );

        Tomcat.addServlet(
                context,
                "helloServlet",
                new HelloServlet()
        );

        context.addServletMappingDecoded(
                "/api/hello",
                "helloServlet"
        );

        Tomcat.addServlet(
                context,
                "catalogServlet",
                new CatalogServlet(catalogService)
        );

        context.addServletMappingDecoded(
                "/api/catalog",
                "catalogServlet"
        );

        context.addServletMappingDecoded(
                "/api/catalog/hookahs",
                "catalogServlet"
        );

        Tomcat.addServlet(
                context,
                "tobaccoServlet",
                new TobaccoServlet(catalogService)
        );

        context.addServletMappingDecoded(
                "/api/catalog/tobaccos",
                "tobaccoServlet"
        );

        Tomcat.addServlet(
                context,
                "additionalServiceServlet",
                new AdditionalServiceServlet(catalogService)
        );

        context.addServletMappingDecoded(
                "/api/catalog/services",
                "additionalServiceServlet"
        );

        Tomcat.addServlet(
                context,
                "customerServlet",
                new CustomerServlet(customerService)
        );

        context.addServletMappingDecoded(
                "/api/customers",
                "customerServlet"
        );

        Tomcat.addServlet(
                context,
                "orderServlet",
                new OrderServlet(
                        orderService,
                        customerService,
                        catalogService
                )
        );

        context.addServletMappingDecoded(
                "/api/orders",
                "orderServlet"
        );

        context.addServletMappingDecoded(
                "/api/orders/*",
                "orderServlet"
        );

        Tomcat.addServlet(
                context,
                "registerServlet",
                new RegisterServlet(authService)
        );

        context.addServletMappingDecoded(
                "/api/auth/register",
                "registerServlet"
        );

        Tomcat.addServlet(
                context,
                "loginServlet",
                new LoginServlet(authService)
        );

        context.addServletMappingDecoded(
                "/api/auth/login",
                "loginServlet"
        );

        Tomcat.addServlet(
                context,
                "logoutServlet",
                new LogoutServlet()
        );

        context.addServletMappingDecoded(
                "/api/auth/logout",
                "logoutServlet"
        );

        Tomcat.addServlet(
                context,
                "meServlet",
                new MeServlet()
        );

        context.addServletMappingDecoded(
                "/api/auth/me",
                "meServlet"
        );

        FilterDef filterDef = new FilterDef();
        filterDef.setFilterName("authFilter");
        filterDef.setFilterClass(AuthFilter.class.getName());
        filterDef.setFilter(new AuthFilter());

        context.addFilterDef(filterDef);

        FilterMap filterMap = new FilterMap();
        filterMap.setFilterName("authFilter");
        filterMap.addURLPattern("/api/*");

        context.addFilterMapBefore(filterMap);

        tomcat.start();

        System.out.println("======================================");
        System.out.println("HookahRental REST API запущен!");
        System.out.println("Адрес: http://localhost:8080");
        System.out.println("Админка: http://localhost:8080/admin");
        System.out.println("Регистрация: /api/auth/register");
        System.out.println("Авторизация: /api/auth/login");
        System.out.println("Текущий пользователь: /api/auth/me");
        System.out.println("Выход: /api/auth/logout");
        System.out.println("AuthFilter: включён");
        System.out.println("======================================");

        tomcat.getServer().await();
    }
}
