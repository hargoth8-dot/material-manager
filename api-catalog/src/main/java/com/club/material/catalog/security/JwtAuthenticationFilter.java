package com.club.material.catalog.security;

import com.club.material.catalog.user.UserService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * - Laisse passer les préflight CORS (OPTIONS)
 * - Valide et parse le token via TokenService.parse(...)
 * - Extrait l'email et les rôles depuis le token
 * - Peuple le SecurityContext avec UserDetails + authorities
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;   // com.club.material.catalog.security.TokenService
    private final UserService userService;     // com.club.material.catalog.user.UserService

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // ✅ Ne jamais bloquer les préflights CORS
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            // Valide signature + expiration
            Jws<Claims> jws = tokenService.parse(jwt);
            Claims claims = jws.getBody();

            final String email = claims.get("email", String.class);
            List<String> roles = claims.get("roles", List.class); // ["ADMIN","USER"]

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userService.loadUserByUsername(email);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                roles != null
                                        // 👉 Ajout du préfixe ROLE_ ici
                                        ? roles.stream()
                                               .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                                               .collect(Collectors.toSet())
                                        : userDetails.getAuthorities()
                        );

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (JwtException | IllegalArgumentException e) {
            // Token invalide/expiré : on n'authentifie pas
        }

        filterChain.doFilter(request, response);
    }
}
