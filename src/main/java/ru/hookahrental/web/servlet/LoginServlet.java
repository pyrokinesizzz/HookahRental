package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ru.hookahrental.domain.User;
import ru.hookahrental.service.AuthService;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

public class LoginServlet extends HttpServlet {

    private final AuthService authService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public LoginServlet(AuthService authService) {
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

            Optional<User> userOptional =
                    authService.authenticate(username, password);

            if (userOptional.isEmpty()) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

                objectMapper.writeValue(
                        response.getWriter(),
                        Map.of("error", "Неверный логин или пароль")
                );

                return;
            }

            User user = userOptional.get();

            // Удаляем старую сессию, если она существовала
            HttpSession oldSession = request.getSession(false);

            if (oldSession != null) {
                oldSession.invalidate();
            }

            // Создаём новую сессию
            HttpSession session = request.getSession(true);

            session.setMaxInactiveInterval(30 * 60);

            session.setAttribute("userId", user.getId().toString());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("role", user.getRole());

            if (user.getCustomerId() != null) {
                session.setAttribute(
                        "customerId",
                        user.getCustomerId().toString()
                );
            }

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of(
                            "message", "Авторизация успешна",
                            "id", user.getId(),
                            "username", user.getUsername(),
                            "role", user.getRole()
                    )
            );

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of("error", "Не удалось выполнить авторизацию")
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
