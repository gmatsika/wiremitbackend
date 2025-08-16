package com.gmatsika.forexservice.config;

import com.gmatsika.forexservice.client.AuthServiceClient;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class TokenValidationFilter extends OncePerRequestFilter {

    private final AuthServiceClient authServiceClient;

    private static final List<String> PUBLIC_PATHS = List.of(
            "/error", "/actuator", "/h2-console", "/swagger-ui",
            "/v3/api-docs", "/swagger-resources", "/webjars",
            "/favicon.ico", "/api/forex/supported-pairs"
    );



    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        String requestPath = request.getRequestURI();

        if (isPublicPath(requestPath)) {
            log.debug("Skipping token validation for public path: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }

        try {
            var authHeader = request.getHeader("Authorization");

            if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
                log.debug("Validating token with Auth Service for request: {}", request.getRequestURI());
                var validationResponse = authServiceClient.validateToken(authHeader);

                if (validationResponse.getStatusCode().is2xxSuccessful() &&
                        validationResponse.getBody() != null) {

                    var userInfo = validationResponse.getBody();
                    var authToken = new UsernamePasswordAuthenticationToken(
                            userInfo.email(), null, List.of());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);

                    log.debug("Token validated successfully for user: {}", userInfo.email());

                    request.setAttribute("currentUser", userInfo);
                } else {
                    log.warn("Token validation failed with status: {}", validationResponse.getStatusCode());
                }
            }
        } catch (Exception e) {
            log.error("Error during token validation: {}", e.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(String requestPath) {
        return PUBLIC_PATHS.stream().anyMatch(requestPath::startsWith);
    }
}
