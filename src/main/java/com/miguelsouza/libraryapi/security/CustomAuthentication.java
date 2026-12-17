package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.Objects;


@Getter
public class CustomAuthentication extends AbstractAuthenticationToken {


    private final Usuario usuario;

    public CustomAuthentication(Usuario usuario) {
        super(converterAuthorities(
                Objects.requireNonNull(usuario, "Usuário obrigatório")
                        .getRoles()
        ));

        this.usuario = usuario;
        super.setAuthenticated(true);
    }

    private static Collection<? extends GrantedAuthority>
    converterAuthorities(List<String> roles) {

        if (roles == null) {
            return List.of();
        }

        return roles.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(role -> !role.isBlank())
                .map(role -> role.startsWith("ROLE_")
                        ? role
                        : "ROLE_" + role)
                .distinct()
                .<GrantedAuthority>map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Usuario getPrincipal() {
        return usuario;
    }

    @Override
    public String getName() {
        return usuario.getLogin();
    }
}