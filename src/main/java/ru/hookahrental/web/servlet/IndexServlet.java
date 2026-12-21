package ru.hookahrental.web.servlet;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;

public class IndexServlet extends HttpServlet {

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        String resource;
        String contentType;

        switch (path) {
            case "/":
            case "/index.html":
                resource = "/web/index.html";
                contentType = "text/html; charset=UTF-8";
                break;

            case "/css/style.css":
                resource = "/web/css/style.css";
                contentType = "text/css; charset=UTF-8";
                break;

            case "/js/app.js":
                resource = "/web/js/app.js";
                contentType = "application/javascript; charset=UTF-8";
                break;

            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
        }

        try (InputStream input = getClass().getResourceAsStream(resource)) {

            if (input == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Ресурс не найден: " + resource
                );
                return;
            }

            response.setContentType(contentType);
            response.setStatus(HttpServletResponse.SC_OK);

            input.transferTo(response.getOutputStream());
        }
    }
}