package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import com.miguelsouza.libraryapi.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomAuthenticationProviderTest {

    @Mock private UsuarioService usuarioService;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private CustomAuthenticationProvider provider;

    @Test
    void deveAutenticarUsuarioComSenhaValida() {
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = usuario(usuarioId, "miguel", "hash");
        when(usuarioService.obterPorLogin("miguel")).thenReturn(usuario);
        when(passwordEncoder.matches("senha", "hash")).thenReturn(true);

        var result = provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("miguel", "senha"));

        assertInstanceOf(UsernamePasswordAuthenticationToken.class, result);
        assertEquals(usuarioId.toString(), result.getName());
        assertTrue(result.isAuthenticated());
    }

    @Test
    void deveRejeitarLoginInexistente() {
        when(usuarioService.obterPorLogin("inexistente")).thenReturn(null);

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("inexistente", "senha")));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void deveRejeitarSenhaInvalida() {
        when(usuarioService.obterPorLogin("miguel"))
                .thenReturn(usuario(UUID.randomUUID(), "miguel", "hash"));
        when(passwordEncoder.matches("errada", "hash")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated("miguel", "errada")));
    }

    @Test
    void deveSuportarSomenteUsernamePasswordAuthenticationToken() {
        assertTrue(provider.supports(UsernamePasswordAuthenticationToken.class));
        assertFalse(provider.supports(org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken.class));
    }

    private Usuario usuario(UUID id, String login, String senha) {
        Usuario usuario = new Usuario();
        usuario.setId(id);
        usuario.setLogin(login);
        usuario.setSenha(senha);
        usuario.setProvider(AuthProvider.LOCAL);
        usuario.setRoles(java.util.List.of("GERENTE"));
        return usuario;
    }
}
