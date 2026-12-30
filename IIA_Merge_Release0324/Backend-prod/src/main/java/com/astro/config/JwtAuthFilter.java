package com.astro.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;
    @Override
protected boolean shouldNotFilter(HttpServletRequest request) {

    String path = request.getServletPath();

    System.out.println("Request URI: " + request.getRequestURI());
    System.out.println("Context Path: " + request.getContextPath());
    System.out.println("Servlet Path: " + path);

    // Remove application context path if present
    String contextPath = request.getContextPath();

    if (path.startsWith(contextPath)) {
        path = path.substring(contextPath.length());
    }

    boolean skip = path.equals("/login")
            || path.equals("/userDetails")
            || path.startsWith("/api/vendor-quotation/vendor-login")
            || path.startsWith("/api/vendor-quotation/VendorStatus/")
            || path.equals("/api/vendor-quotation/change-password")
            || path.equals("/api/vendor-quotation/forgot-password")
            || path.startsWith("/api/vendor-master-util/")
            || path.startsWith("/swagger-ui/")
            || path.equals("/swagger-ui.html")
            || path.startsWith("/v2/api-docs/")
            || path.startsWith("/swagger-resources/")
            || path.startsWith("/webjars/")
            || path.startsWith("/file/");

    System.out.println("Normalized Path: " + path);
    System.out.println("Skip JWT Filter: " + skip);

    return skip;
}

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String authHeader = request.getHeader("Authorization");

            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);

                if (jwtUtil.validateToken(token)) {
                    String userId = jwtUtil.extractUserId(token);
                    List<String> roles = jwtUtil.extractRoles(token);

                    UserContextHolder.set(userId);

                    List<SimpleGrantedAuthority> authorities = roles.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .collect(Collectors.toList());

                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(userId, null, authorities);

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                } else {
                    String msg = jwtUtil.isTokenExpired(token)
                            ? "Token has expired. Please login again."
                            : "Invalid token.";
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                    response.getWriter().write("{\"error\":\"Unauthorized\",\"message\":\"" + msg + "\"}");
                    return;
                }
            }

            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();
            SecurityContextHolder.clearContext();
        }
    }
}
