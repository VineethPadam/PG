package com.example.pgmanagement.pg.security;

import com.example.pgmanagement.pg.dto.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * Handles 403 Forbidden errors at the Security filter level.
 *
 * When an authenticated user tries to access an endpoint they don't
 * have the role for (e.g., a CUSTOMER hitting /api/admin/**),
 * this handler returns a clean JSON response instead of the default HTML.
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper;

    // Constructor Injection of Spring-managed ObjectMapper (Jackson 3)
    public CustomAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException)
            throws IOException, ServletException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.FORBIDDEN.value());

        ApiResponse<Void> apiResponse = ApiResponse.error(
                "Access denied — you do not have permission to access this resource"
        );

        objectMapper.writeValue(response.getOutputStream(), apiResponse);
    }
}
