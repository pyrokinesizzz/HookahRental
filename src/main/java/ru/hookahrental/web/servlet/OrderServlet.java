package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ru.hookahrental.domain.*;
import ru.hookahrental.exception.ResourceNotFoundException;
import ru.hookahrental.service.OrderService;
import ru.hookahrental.service.CustomerService;
import ru.hookahrental.service.CatalogService;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class OrderServlet extends HttpServlet {

    private final OrderService orderService;
    private final CustomerService customerService;
    private final CatalogService catalogService;

    private final ObjectMapper objectMapper =
            new ObjectMapper()
                    .registerModule(new JavaTimeModule())
                    .disable(
                            SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
                    );

    public OrderServlet(
            OrderService orderService,
            CustomerService customerService,
            CatalogService catalogService
    ) {
        this.orderService = orderService;
        this.customerService = customerService;
        this.catalogService = catalogService;
    }

    // =========================
    // GET: получение заказов
    // =========================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (!isAdmin(request) && !isUser(request)) {
            sendUnauthorized(response);
            return;
        }

        String path = request.getPathInfo();

        try {

            // Получение заказов
            // ADMIN получает все заказы
            // USER получает только свои

            if (path == null || path.equals("/")) {

                List<Order> orders;

                if (isAdmin(request)) {
                    orders = orderService.getAllOrders();
                } else {
                    String customerId = getCustomerId(request);

                    if (customerId == null) {
                        sendForbidden(response);
                        return;
                    }

                    orders = orderService.getOrdersByCustomer(
                            parseUuid(customerId)
                    );
                }

                objectMapper.writeValue(
                        response.getWriter(),
                        orders
                );

                return;
            }

            String[] parts = path.split("/");

            // Получение заказов конкретного клиента

            if (parts.length == 3 && parts[1].equals("customer")) {

                UUID customerId = parseUuid(parts[2]);

                // USER может смотреть только свои заказы
                if (isUser(request)
                        && !customerId.toString().equals(
                        getCustomerId(request)
                )) {

                    sendForbidden(response);
                    return;
                }

                List<Order> orders =
                        orderService.getOrdersByCustomer(customerId);

                objectMapper.writeValue(
                        response.getWriter(),
                        orders
                );

                return;
            }

            // Получение заказа по ID

            if (parts.length == 2) {

                UUID orderId = parseUuid(parts[1]);

                Order order = orderService.findOrderById(orderId);

                // Проверяем владельца заказа
                if (isUser(request)) {

                    String customerId = getCustomerId(request);

                    if (customerId == null
                            || !order.getCustomer().getId().toString()
                            .equals(customerId)) {

                        sendForbidden(response);
                        return;
                    }
                }

                objectMapper.writeValue(
                        response.getWriter(),
                        order
                );

                return;
            }

            sendError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "Адрес не найден"
            );

        } catch (ResourceNotFoundException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
        }
    }

    // =========================
    // POST: создание заказа
    // =========================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (!isAdmin(request) && !isUser(request)) {
            sendUnauthorized(response);
            return;
        }

        String path = request.getPathInfo();

        if (path != null && !path.equals("/")) {

            sendError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    "Адрес не найден"
            );

            return;
        }

        JsonNode json;

        try {

            json = objectMapper.readTree(request.getInputStream());

        } catch (JsonProcessingException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Некорректный JSON"
            );

            return;
        }

        if (json == null || !json.isObject()) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Необходимо передать JSON-объект"
            );

            return;
        }

        try {

            // Получение ID клиента
            // USER всегда использует свой customerId из сессии

            UUID customerId;

            if (isUser(request)) {

                String sessionCustomerId = getCustomerId(request);

                if (sessionCustomerId == null) {
                    sendForbidden(response);
                    return;
                }

                customerId = parseUuid(sessionCustomerId);

            } else {

                customerId = parseUuid(
                        requiredText(json, "customerId")
                );
            }

            // Получение ID кальяна

            UUID hookahId = parseUuid(
                    requiredText(json, "hookahId")
            );

            // Получение клиента

            Customer customer =
                    customerService.findCustomerById(customerId);

            // Получение кальяна

            Hookah hookah =
                    catalogService.findHookahById(hookahId);

            // Получение табаков

            List<Tobacco> tobaccos = new ArrayList<>();

            JsonNode tobaccoIds = json.get("tobaccoIds");

            if (tobaccoIds == null || !tobaccoIds.isArray()) {

                throw new IllegalArgumentException(
                        "tobaccoIds должен быть массивом"
                );
            }

            for (JsonNode id : tobaccoIds) {

                if (!id.isTextual()) {

                    throw new IllegalArgumentException(
                            "UUID табака должен быть строкой"
                    );
                }

                tobaccos.add(
                        catalogService.findTobaccoById(
                                parseUuid(id.asText())
                        )
                );
            }

            // Получение дополнительных услуг

            List<AdditionalService> additionalServices =
                    new ArrayList<>();

            JsonNode serviceIds = json.get("additionalServiceIds");

            if (serviceIds == null || !serviceIds.isArray()) {

                throw new IllegalArgumentException(
                        "additionalServiceIds должен быть массивом"
                );
            }

            for (JsonNode id : serviceIds) {

                if (!id.isTextual()) {

                    throw new IllegalArgumentException(
                            "UUID услуги должен быть строкой"
                    );
                }

                additionalServices.add(
                        catalogService.findAdditionalServiceById(
                                parseUuid(id.asText())
                        )
                );
            }

            // Получение адреса

            JsonNode addressJson = json.get("address");

            if (addressJson == null || !addressJson.isObject()) {

                throw new IllegalArgumentException(
                        "Необходимо указать адрес"
                );
            }

            Address address = new Address(
                    requiredText(addressJson, "city"),
                    requiredText(addressJson, "street"),
                    requiredText(addressJson, "house"),
                    addressJson.hasNonNull("apartment")
                            ? addressJson.get("apartment").asText()
                            : null
            );

            // Получение даты начала и окончания

            LocalDateTime startDate = LocalDateTime.parse(
                    requiredText(json, "startDate")
            );

            LocalDateTime endDate = LocalDateTime.parse(
                    requiredText(json, "endDate")
            );

            // Создание заказа

            Order order = orderService.createOrder(
                    customer,
                    hookah,
                    tobaccos,
                    address,
                    additionalServices,
                    startDate,
                    endDate
            );

            response.setStatus(HttpServletResponse.SC_CREATED);

            objectMapper.writeValue(
                    response.getWriter(),
                    order
            );

        } catch (DateTimeParseException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Неверный формат даты. Используйте yyyy-MM-ddTHH:mm:ss"
            );

        } catch (ResourceNotFoundException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IllegalStateException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage()
            );
        }
    }

    // =========================
    // PUT: изменение статуса
    // =========================

    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        if (getRole(request) == null) {
            sendUnauthorized(response);
            return;
        }

        // Изменять статусы может только ADMIN

        if (!isAdmin(request)) {
            sendForbidden(response);
            return;
        }

        String path = request.getPathInfo();

        if (path == null) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Не указан адрес операции"
            );

            return;
        }

        String[] parts = path.split("/");

        if (parts.length != 3) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Неверный формат адреса"
            );

            return;
        }

        try {

            UUID orderId = parseUuid(parts[1]);

            String action = parts[2];

            switch (action) {

                case "confirm":
                    orderService.confirmOrder(orderId);
                    break;

                case "cancel":
                    orderService.cancelOrder(orderId);
                    break;

                case "complete":
                    orderService.completeOrder(orderId);
                    break;

                default:

                    sendError(
                            response,
                            HttpServletResponse.SC_NOT_FOUND,
                            "Неизвестная операция"
                    );

                    return;
            }

            response.setStatus(HttpServletResponse.SC_OK);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of(
                            "message", "Статус заказа успешно изменён",
                            "orderId", orderId.toString()
                    )
            );

        } catch (ResourceNotFoundException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );

        } catch (IllegalStateException e) {

            sendError(
                    response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage()
            );
        }
    }

    // =========================
    // Работа с сессией
    // =========================

    private String getRole(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (String) session.getAttribute("role");
    }

    private String getCustomerId(HttpServletRequest request) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        return (String) session.getAttribute("customerId");
    }

    private boolean isAdmin(HttpServletRequest request) {
        return "ADMIN".equals(getRole(request));
    }

    private boolean isUser(HttpServletRequest request) {
        return "USER".equals(getRole(request));
    }

    // =========================
    // Обработка ошибок
    // =========================

    private void sendUnauthorized(HttpServletResponse response)
            throws IOException {

        sendError(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                "Необходимо авторизоваться"
        );
    }

    private void sendForbidden(HttpServletResponse response)
            throws IOException {

        sendError(
                response,
                HttpServletResponse.SC_FORBIDDEN,
                "Недостаточно прав для выполнения операции"
        );
    }

    // Проверка обязательного текстового поля

    private String requiredText(JsonNode json, String field) {

        if (json == null
                || !json.hasNonNull(field)
                || !json.get(field).isTextual()
                || json.get(field).asText().isBlank()) {

            throw new IllegalArgumentException(
                    "Необходимо указать поле: " + field
            );
        }

        return json.get(field).asText();
    }

    // Проверка UUID

    private UUID parseUuid(String value) {

        try {

            UUID uuid = UUID.fromString(value);

            if (!uuid.toString().equalsIgnoreCase(value)) {
                throw new IllegalArgumentException();
            }

            return uuid;

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Некорректный UUID: " + value
            );
        }
    }

    // Отправка ошибки в формате JSON

    private void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);

        objectMapper.writeValue(
                response.getWriter(),
                Map.of(
                        "error",
                        message != null
                                ? message
                                : "Ошибка обработки запроса"
                )
        );
    }
}
