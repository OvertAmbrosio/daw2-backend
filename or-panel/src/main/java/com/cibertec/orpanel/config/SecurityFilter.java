package com.cibertec.orpanel.config;

import com.cibertec.orpanel.integration.auth.AuthClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class SecurityFilter extends OncePerRequestFilter {
    private final AuthClient authClient;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    // Endpoints públicos del orquestador que NO requieren token
    private final List<String> publicPaths = Arrays.asList(
            "/api/auth/login"
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        return publicPaths.stream().anyMatch(p -> pathMatcher.match(p, path));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendErrorResponse(response, HttpStatus.UNAUTHORIZED, "Token invalido.");
            return;
        }

        String route = request.getRequestURI();
        String method = request.getMethod();

        try {
            boolean isAuthorized = authClient.validate(authHeader, route, method);

            if (isAuthorized) {
                filterChain.doFilter(request, response);
            } else {
                sendErrorResponse(response, HttpStatus.FORBIDDEN, "Acceso denegado. Permisos insuficientes.");
            }
        } catch (Exception e) {
            sendErrorResponse(response, HttpStatus.INTERNAL_SERVER_ERROR, "Servidor no disponible temporalmente.");
        }
    }

    private void sendErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String json = String.format("{\"status\": %d, \"error\": \"%s\"}", status.value(), message);
        response.getWriter().write(json);
    }
}
