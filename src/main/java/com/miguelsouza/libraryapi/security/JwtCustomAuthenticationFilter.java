package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.service.UsuarioService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtCustomAuthenticationFilter
        extends OncePerRequestFilter {

    private final UsuarioService usuarioService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            filterChain.doFilter(request, response);
            return;
        }

        String tokenType = jwtAuth.getToken()
                .getClaimAsString("token_type");

        // Tokens de aplicações permanecem como JwtAuthenticationToken.
        if ("client".equals(tokenType)) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!"user".equals(tokenType)) {
            rejeitar(response);
            return;
        }

        String subject = jwtAuth.getToken().getSubject();

        if (subject == null || subject.isBlank()) {
            rejeitar(response);
            return;
        }

        UUID usuarioId;

        try {
            usuarioId = UUID.fromString(subject);
        } catch (IllegalArgumentException exception) {
            rejeitar(response);
            return;
        }

        var usuario = usuarioService.obterPorId(usuarioId)
                .orElse(null);

        if (usuario == null) {
            rejeitar(response);
            return;
        }

        SecurityContextHolder.getContext()
                .setAuthentication(
                        UsuarioAuthenticationFactory.criar(usuario)
                );

        filterChain.doFilter(request, response);
    }

    private void rejeitar(HttpServletResponse response)
            throws IOException {
        SecurityContextHolder.clearContext();

        response.sendError(
                HttpServletResponse.SC_UNAUTHORIZED,
                "Token inválido"
        );
    }
}