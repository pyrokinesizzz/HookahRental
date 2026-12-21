package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.hookahrental.domain.Customer;
import ru.hookahrental.exception.ResourceNotFoundException;
import ru.hookahrental.service.CustomerService;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class CustomerServlet extends HttpServlet {

    private final CustomerService customerService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public CustomerServlet(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            List<Customer> customers =
                    customerService.getAllCustomers();

            response.setStatus(HttpServletResponse.SC_OK);

            objectMapper.writeValue(
                    response.getWriter(), customers);

        } catch (ResourceNotFoundException e) {
            sendError(response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage());

        } catch (IllegalArgumentException e) {
            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage());

        } catch (IllegalStateException e) {
            sendError(response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage());
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonNode json;

        try {
            json = objectMapper.readTree(request.getInputStream());

        } catch (JsonProcessingException e) {
            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Некорректный JSON");
            return;
        }

        if (json == null
                || !json.hasNonNull("name")
                || !json.hasNonNull("phone")
                || !json.get("name").isTextual()
                || !json.get("phone").isTextual()) {

            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Необходимо указать name и phone");
            return;
        }

        String name = json.get("name").asText();
        String phone = json.get("phone").asText();

        try {
            Customer customer =
                    customerService.createCustomer(name, phone);

            response.setStatus(HttpServletResponse.SC_CREATED);

            objectMapper.writeValue(
                    response.getWriter(), customer);

        } catch (ResourceNotFoundException e) {
            sendError(response,
                    HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage());

        } catch (IllegalArgumentException e) {
            sendError(response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage());

        } catch (IllegalStateException e) {
            sendError(response,
                    HttpServletResponse.SC_CONFLICT,
                    e.getMessage());
        }
    }

    private void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);

        objectMapper.writeValue(
                response.getWriter(),
                Map.of("error", message != null
                        ? message : "Ошибка обработки запроса")
        );
    }
}