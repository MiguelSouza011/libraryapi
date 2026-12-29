package com.miguelsouza.libraryapi.service;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.security.UsuarioAuthenticationFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    private static final String ISSUER = "https://library.example";
    private static final String AUDIENCE = "libraryapi";

    @Mock private JwtEncoder jwtEncoder;
    @Mock private Jwt jwt;
    @InjectMocks private TokenService tokenService;

    @Test
    void deveGerarTokenComClaimsDeUsuarioEExpiracaoDeUmaHora() {
        Usuario usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setLogin("miguel");
        usuario.setEmail("miguel@email.com");
        usuario.setRoles(List.of("GERENTE"));
        ReflectionTestUtils.setField(tokenService, "issuer", ISSUER);
        ReflectionTestUtils.setField(tokenService, "audience", AUDIENCE);
        when(jwtEncoder.encode(any())).thenReturn(jwt);
        when(jwt.getTokenValue()).thenReturn("jwt-assinado");

        String token = tokenService.generateToken(UsuarioAuthenticationFactory.criar(usuario));

        assertEquals("jwt-assinado", token);
        ArgumentCaptor<JwtEncoderParameters> captor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(captor.capture());
        JwtClaimsSet claims = captor.getValue().getClaims();
        assertEquals(usuario.getId().toString(), claims.getSubject());
        assertEquals(ISSUER, claims.getIssuer().toString());
        assertEquals(List.of(AUDIENCE), claims.getAudience());
        assertEquals("user", claims.getClaimAsString("token_type"));
        assertEquals(List.of("ROLE_GERENTE"), claims.getClaimAsStringList("authorities"));
        assertEquals(Duration.ofMinutes(60),
                Duration.between(claims.getIssuedAt(), claims.getExpiresAt()));
    }
}
