package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.service.CatalogService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class AdditionalServiceServlet extends HttpServlet {

    private final CatalogService catalogService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AdditionalServiceServlet(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<AdditionalService> services =
                catalogService.getAllAdditionalServices();

        objectMapper.writeValue(response.getWriter(), services);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {
            JsonNode json = objectMapper.readTree(request.getInputStream());

            if (json == null
                    || !json.path("name").isTextual()
                    || !json.path("description").isTextual()
                    || !json.path("price").isNumber()) {

                sendError(response, 400,
                        "Укажите name, description и price");
                return;
            }

            String name = json.get("name").asText().trim();
            String description = json.get("description").asText().trim();
            BigDecimal price = json.get("price").decimalValue();

            if (name.isBlank() || price.signum() < 0) {
                sendError(response, 400,
                        "Некорректное название или цена");
                return;
            }

            AdditionalService service =
                    catalogService.addAdditionalService(
                            name, description, price);

            response.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(response.getWriter(), service);

        } catch (JsonProcessingException e) {
            sendError(response, 400, "Некорректный JSON");

        } catch (IllegalArgumentException e) {
            sendError(response, 400, e.getMessage());

        } catch (IllegalStateException e) {
            sendError(response, 409, e.getMessage());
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