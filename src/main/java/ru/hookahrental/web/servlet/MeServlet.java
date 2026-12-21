package ru.hookahrental.web.servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class MeServlet extends HttpServlet {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            objectMapper.writeValue(
                    response.getWriter(),
                    Map.of("error", "Пользователь не авторизован")
            );
            return;
        }

        objectMapper.writeValue(
                response.getWriter(),
                Map.of(
                        "id", session.getAttribute("userId"),
                        "username", session.getAttribute("username"),
                        "role", String.valueOf(session.getAttribute("role"))
                )
        );
    }
}