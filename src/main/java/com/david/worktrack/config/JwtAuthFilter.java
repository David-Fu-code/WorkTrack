package com.david.worktrack.config;

import com.david.worktrack.service.AppUserService;
import com.david.worktrack.service.JwtService;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final AppUserService appUserService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/v1/auth/")
                || path.equals("/api/v1/forgot-password")
                || path.equals("/api/v1/reset-password");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // This reads the HTTP header
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // if no Authorization header or not Bearer -> skip
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }
        try {
            // JWT extraction and validation
            jwt = authHeader.substring(7); // Remove "Bearer " (7 characters) → get the raw token.
            username = jwtService.extractUsername(jwt);

            if(username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = appUserService.loadUserByUsername(username);
                if (jwtService.isTokenValid(jwt, userDetails.getUsername())) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                    );

                    // Attach request details (IP address of client, More request metadata, etc.)
                    // adds request metadata to the token — so later in the request chain, the app (or Spring Security) can access it.
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (ExpiredJwtException ex) {
            SecurityContextHolder.clearContext();
            log.debug("expired JWT on {}: {}", request.getRequestURI(), ex.getMessage());
        } catch (JwtException ex) {
            SecurityContextHolder.clearContext();
            log.debug("invalid JWT on {}: {}", request.getRequestURI(), ex.getMessage());
        } catch (Exception ex) {
            // Non-JWT error (e.g., failed to load user)
            SecurityContextHolder.clearContext();
            log.error("Unexpected error while processing JWT on {}", request.getRequestURI(), ex);
        }

        //Continue with next filter / After setting authentication, the request continues to the controller.
        filterChain.doFilter(request, response);
    }
}
