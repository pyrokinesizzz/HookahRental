package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.service.CatalogService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class TobaccoServlet extends HttpServlet {

    private final CatalogService catalogService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public TobaccoServlet(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<Tobacco> tobaccos = catalogService.getAllTobaccos();

        objectMapper.writeValue(response.getWriter(), tobaccos);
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
            sendError(response, 400, "Некорректный JSON");
            return;
        }

        if (json == null
                || !json.path("brand").isTextual()
                || !json.path("flavor").isTextual()
                || !json.path("weight").isIntegralNumber()
                || !json.path("weight").canConvertToInt()
                || !json.path("price").isNumber()) {

            sendError(response, 400,
                    "Укажите brand, flavor, weight и price");
            return;
        }

        String brand = json.get("brand").asText().trim();
        String flavor = json.get("flavor").asText().trim();
        int weight = json.get("weight").asInt();
        BigDecimal price = json.get("price").decimalValue();

        if (brand.isBlank()
                || flavor.isBlank()
                || weight <= 0
                || price.signum() < 0) {

            sendError(response, 400,
                    "Некорректные данные табака");
            return;
        }

        try {
            Tobacco tobacco = catalogService.addTobacco(
                    brand, flavor, weight, price);

            response.setStatus(HttpServletResponse.SC_CREATED);
            objectMapper.writeValue(response.getWriter(), tobacco);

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