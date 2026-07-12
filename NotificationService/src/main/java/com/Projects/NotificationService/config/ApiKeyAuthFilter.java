package com.Projects.NotificationService.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String HEADER = "X-API-KEY";

    private final AuthenticationManager authenticationManager;

    public ApiKeyAuthFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader(HEADER);

        if (apiKey != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                ApiKeyAuthenticationToken authRequest =
                        new ApiKeyAuthenticationToken(apiKey);
                authRequest.setDetails(request);

                var authResult = authenticationManager.authenticate(authRequest);

                SecurityContextHolder.getContext().setAuthentication(authResult);



            } catch (Exception ex) {
                SecurityContextHolder.clearContext();
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}

//public class ApiKeyAuthFilter extends OncePerRequestFilter {
//
//    private static final String HEADER = "X-API-KEY";
//
//    private final AuthenticationManager authenticationManager;
//
//    public ApiKeyAuthFilter(AuthenticationManager authenticationManager) {
//        this.authenticationManager = authenticationManager;
//    }
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain) throws ServletException, IOException {
//
//        String apiKey = request.getHeader(HEADER);
//
//        if (apiKey != null) {
//            try {
//                ApiKeyAuthenticationToken authRequest =
//                        new ApiKeyAuthenticationToken(null);
//
//                authRequest.setDetails(apiKey); // pass raw key
//
//                var authResult = authenticationManager.authenticate(
//                        new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(null, apiKey)
//                );
//
//                SecurityContextHolder.getContext().setAuthentication(authResult);
//
//            } catch (Exception ex) {
//                SecurityContextHolder.clearContext();
//                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, ex.getMessage());
//                return;
//            }
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}
