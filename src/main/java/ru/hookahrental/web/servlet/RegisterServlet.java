package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ru.hookahrental.domain.User;
import ru.hookahrental.service.AuthService;

import java.io.IOException;
import java.util.Map;

public class RegisterServlet extends HttpServlet {

    private final AuthService authService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RegisterServlet(AuthService authService) {
        this.authService = authService;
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

            String username = getText(json, "username");
            String password = getText(json, "password");
            String name = getText(json, "name");
            String phone = getText(json, "phone");

            User user = authService.register(
                    username,
                    password,
                    name,
                    phone
            );

            response.setStatus(HttpServletResponse.SC_CREATED);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of(
                            "message", "Регистрация прошла успешно",
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "role", user.getRole()
                    )
            );

        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of("error", e.getMessage())
            );

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of("error", "Ошибка при регистрации")
            );
        }
    }

    private String getText(JsonNode json, String field) {
        JsonNode value = json.get(field);

        return value == null || value.isNull()
                ? null
                : value.asText();
    }
}
