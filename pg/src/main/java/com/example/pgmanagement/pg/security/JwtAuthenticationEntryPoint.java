package com.example.pgmanagement.pg.security;

import com.example.pgmanagement.pg.dto.ApiResponse;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * Handles 401 Unauthorized errors at the Security filter level.
 *
 * When an unauthenticated request hits a protected endpoint,
 * Spring Security calls this entry point INSTEAD of returning the
 * default HTML error page. We return a clean JSON ApiResponse.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper;

    // Constructor Injection of Spring-managed ObjectMapper (Jackson 3)
    public JwtAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException)
            throws IOException, ServletException {

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        ApiResponse<Void> apiResponse = ApiResponse.error(
                "Unauthorized — please provide a valid JWT token"
        );

        objectMapper.writeValue(response.getOutputStream(), apiResponse);
    }
}
