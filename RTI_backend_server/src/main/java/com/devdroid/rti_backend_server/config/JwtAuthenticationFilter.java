package com.devdroid.rti_backend_server.config;

import com.devdroid.rti_backend_server.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT Authentication Filter
 * intercept incoming API requests, extract the JWT token, validate it, and set the authentication context
 * Essentially, it checks "Is this request authenticated? If yes, who is the user and what are their roles?"
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    private final JwtService jwtService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Allow CORS preflight through
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            logger.debug("shouldNotFilter: true (OPTIONS) for {}", request.getRequestURI());
            return true;
        }

        // Prefer servletPath (no context path) when available, fallback to requestURI
        String servletPath = request.getServletPath();
        String pathToCheck = (servletPath != null && !servletPath.isEmpty()) ? servletPath : request.getRequestURI();

        // Normalize trailing slash
        if (pathToCheck.endsWith("/") && pathToCheck.length() > 1) {
            pathToCheck = pathToCheck.substring(0, pathToCheck.length() - 1);
        }

        // Public auth endpoints that do not require JWT
        boolean skip = "/auth/login".equals(pathToCheck)
                || "/auth/register".equals(pathToCheck)
                || "/auth/forgot-password".equals(pathToCheck)
                || "/error".equals(pathToCheck)
                || "/favicon.ico".equals(pathToCheck)
                || "/actuator/health".equals(pathToCheck);

        logger.debug("shouldNotFilter: {} for requestURI={}, servletPath={}", skip, request.getRequestURI(), servletPath);
        return skip;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // Extract JWT token from Authorization header(other than auth endpoints)
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String userEmail;

        // Check if Authorization header is present and starts with "Bearer "
        /*When the JWT Authorization header is missing or malformed,
        * the filter doesn't immediately reject the request —
        * it simply skips authentication and allows the request to continue through the rest of the Spring Security chain.
        * */
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        //if jwt header is present
        //then Extract token
        jwt = authHeader.substring(7); // Remove "Bearer " prefix

        try {
            // Extract email from token
            userEmail = jwtService.extractEmail(jwt);

            // If email exists and no authentication is set in context
            if (userEmail != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // Validate token
                if (jwtService.validateToken(jwt, userEmail)) {

                    // Extract role from token
                    String role = jwtService.extractRole(jwt);
                    Long userId = jwtService.extractUserId(jwt);

                    // Create authentication token with role
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userEmail,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role))
                    );

                    // Set additional details
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                    // Set authentication in security context
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    // Add userId to request attributes for controllers to use
                    request.setAttribute("userId", userId);
                    request.setAttribute("userEmail", userEmail);
                    request.setAttribute("userRole", role);
                }
            }
        } catch (Exception e) {
            // Token is invalid -> return explicit 401 JSON response so client sees clear message
            logger.error("JWT validation failed: {}", e.getMessage());

            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);

            Map<String, Object> body = new HashMap<>();
            body.put("success", false);
            body.put("message", "Unauthorized: Authentication token is missing or invalid");
            body.put("data", null);
            body.put("path", request.getServletPath());

            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(response.getOutputStream(), body);
            return;
        }

        filterChain.doFilter(request, response);
    }
}
