package com.requestmanagement.system.config;

import com.requestmanagement.system.service.CurrentUserProvider;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class CurrentUserFilter extends OncePerRequestFilter {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final CurrentUserProvider provider;

    public CurrentUserFilter(CurrentUserProvider provider) {
        this.provider = provider;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String header = request.getHeader(USER_ID_HEADER);
        if (header != null && !header.isBlank()) {
            try {
                provider.setCurrentUserId(Long.parseLong(header.trim()));
            } catch (NumberFormatException ignored) {

            }
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            provider.clear();
        }
    }
}
