
package ru.hookahrental.web.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class AuthFilter implements Filter {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void doFilter(
            ServletRequest servletRequest,
            ServletResponse servletResponse,
            FilterChain chain
    ) throws IOException, ServletException {

        HttpServletRequest request =
                (HttpServletRequest) servletRequest;

        HttpServletResponse response =
                (HttpServletResponse) servletResponse;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        String method = request.getMethod();

        if (isPublicPath(path, method)) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);

        String role = session == null
                ? null
                : (String) session.getAttribute("role");

        if (!"USER".equals(role) && !"ADMIN".equals(role)) {
            sendError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Необходимо авторизоваться"
            );
            return;
        }

        if (isCustomerPath(path) && !"ADMIN".equals(role)) {
            sendError(
                    response,
                    HttpServletResponse.SC_FORBIDDEN,
                    "Доступ разрешён только администратору"
            );
            return;
        }

        if (isCatalogPath(path)
                && !"GET".equalsIgnoreCase(method)
                && !"ADMIN".equals(role)) {

            sendError(
                    response,
                    HttpServletResponse.SC_FORBIDDEN,
                    "Изменять каталог может только администратор"
            );
            return;
        }

        if (isOrderManagementRequest(path, method)
                && !"ADMIN".equals(role)) {

            sendError(
                    response,
                    HttpServletResponse.SC_FORBIDDEN,
                    "Управлять заказами может только администратор"
            );
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path, String method) {

        return path.equals("/api/hello")
                || path.equals("/api/catalog")
                && "GET".equalsIgnoreCase(method)
                || path.startsWith("/api/catalog/")
                && "GET".equalsIgnoreCase(method)
                || path.equals("/api/auth/register")
                || path.equals("/api/auth/login")
                || path.equals("/api/auth/logout")
                || path.equals("/api/auth/me");
    }

    private boolean isCatalogPath(String path) {

        return path.equals("/api/catalog")
                || path.startsWith("/api/catalog/");
    }

    private boolean isCustomerPath(String path) {

        return path.equals("/api/customers")
                || path.startsWith("/api/customers/");
    }

    private boolean isOrderManagementRequest(
            String path,
            String method
    ) {

        if (!path.equals("/api/orders")
                && !path.startsWith("/api/orders/")) {
            return false;
        }

        if ("PUT".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method)) {
            return true;
        }

        return path.endsWith("/confirm")
                || path.endsWith("/cancel")
                || path.endsWith("/finish");
    }

    private void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        objectMapper.writeValue(
                response.getWriter(),
                Map.of("error", message)
        );
    }

    @Override
    public void destroy() {
    }
}
