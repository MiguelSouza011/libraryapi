package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Objects;

public final class UsuarioAuthenticationFactory {

    private UsuarioAuthenticationFactory() {
    }

    public static UsernamePasswordAuthenticationToken criar(
            Usuario usuario
    ) {

        var authorities = usuario.getRoles()
                .stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .map(role -> role.startsWith("ROLE_")
                        ? role
                        : "ROLE_" + role)
                .distinct()
                .map(SimpleGrantedAuthority::new)
                .toList();

        return UsernamePasswordAuthenticationToken
                .authenticated(
                        usuario.getId().toString(),
                        null,
                        authorities
                );
    }
}
