package com.example.pgmanagement.pg.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT Authentication Filter — runs once per request before reaching controllers.
 *
 * Flow:
 * 1. Extract the "Authorization: Bearer <token>" header
 * 2. Parse the JWT and extract the username
 * 3. Load the user from the database via CustomUserDetailsService
 * 4. Validate the token (signature + expiry + username match)
 * 5. If valid, set the authenticated user in Spring's SecurityContext
 * 6. If invalid or missing, let the request continue unauthenticated
 *    (Spring Security will reject it if the endpoint requires auth)
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final CustomUserDetailsService userDetailsService;

    // Constructor Injection
    public JwtAuthenticationFilter(JwtUtil jwtUtil, CustomUserDetailsService userDetailsService) {
        this.jwtUtil = jwtUtil;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Extract the Authorization header
        String authHeader = request.getHeader("Authorization");

        // 2. Check if the header is present and starts with "Bearer "
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No JWT provided — let the request continue (will be rejected
            // by Spring Security if the endpoint requires authentication)
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Extract the token (strip "Bearer " prefix)
        String token = authHeader.substring(7);

        try {
            // 4. Extract username from the token
            String username = jwtUtil.extractUsername(token);

            // 5. Only authenticate if username is valid and no authentication exists yet
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 6. Load the full user details from the database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 7. Validate token against the loaded user
                if (jwtUtil.validateToken(token, userDetails.getUsername())) {

                    // 8. Create authentication token with user's authorities
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,  // credentials not needed post-authentication
                                    userDetails.getAuthorities()
                            );

                    // 9. Attach request details (IP address, session ID, etc.)
                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    // 10. Set the authentication in the SecurityContext
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (Exception e) {
            // Token is invalid/expired/malformed — clear context and let
            // Spring Security handle the 401 response
            SecurityContextHolder.clearContext();
        }

        // 11. Continue the filter chain
        filterChain.doFilter(request, response);
    }
}
