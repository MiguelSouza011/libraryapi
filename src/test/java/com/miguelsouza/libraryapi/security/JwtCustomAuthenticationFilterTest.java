package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.service.UsuarioService;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtCustomAuthenticationFilterTest {

    @Mock private UsuarioService usuarioService;
    @Mock private FilterChain filterChain;
    @InjectMocks private JwtCustomAuthenticationFilter filter;

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveConverterJwtParaUsuarioDaAplicacao() throws Exception {
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario();
        usuario.setId(usuarioId);
        usuario.setLogin("miguel");
        usuario.setRoles(java.util.List.of("GERENTE"));
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(usuarioId.toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .claim("token_type", "user")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        when(usuarioService.obterPorId(usuarioId)).thenReturn(Optional.of(usuario));

        var response = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest(), response, filterChain);

        var authentication = SecurityContextHolder.getContext().getAuthentication();
        assertInstanceOf(UsernamePasswordAuthenticationToken.class, authentication);
        assertEquals(usuarioId.toString(), authentication.getName());
        assertEquals(200, response.getStatus());
        verify(filterChain).doFilter(any(), any());
    }

    @Test
    void deveRejeitarJwtQuandoUsuarioNaoExiste() throws Exception {
        UUID usuarioId = UUID.randomUUID();
        Jwt jwt = Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject(usuarioId.toString())
                .issuedAt(Instant.now())
                .expiresAt(Instant.now().plusSeconds(60))
                .claim("token_type", "user")
                .build();
        SecurityContextHolder.getContext().setAuthentication(new JwtAuthenticationToken(jwt));
        when(usuarioService.obterPorId(usuarioId)).thenReturn(Optional.empty());

        var response = new MockHttpServletResponse();
        filter.doFilter(new MockHttpServletRequest(), response, filterChain);

        assertEquals(401, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        verifyNoInteractions(filterChain);
    }

}
