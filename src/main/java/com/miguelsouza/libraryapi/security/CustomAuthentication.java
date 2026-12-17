package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import java.io.Serial;
import java.io.Serializable;
import java.io.ObjectInputStream;
import java.io.InvalidObjectException;
import java.util.UUID;
import lombok.Getter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Collection;
import java.util.List;
import java.util.Objects;


@Getter
public class CustomAuthentication extends AbstractAuthenticationToken {


    @Serial
    private static final long serialVersionUID = 1L;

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

    /**
     * Spring Session serializa o SecurityContext. Persistimos somente identidade e
     * permissões, nunca a entidade JPA completa, senha/hash ou detalhes da requisição.
     */
    @Serial
    private Object writeReplace() {
        List<String> roles = usuario.getRoles() == null ? List.of() :
                usuario.getRoles().stream().filter(Objects::nonNull).toList();
        return new SessionSnapshot(usuario.getId(), usuario.getLogin(), usuario.getEmail(),
                roles, usuario.getProvider(), isAuthenticated());
    }

    @Serial
    private void readObject(ObjectInputStream stream) throws InvalidObjectException {
        throw new InvalidObjectException("Serialization proxy required");
    }

    private record SessionSnapshot(UUID id, String login, String email, List<String> roles,
                                   AuthProvider provider, boolean authenticated) implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Serial
        private Object readResolve() {
            Usuario snapshot = new Usuario();
            snapshot.setId(id);
            snapshot.setLogin(login);
            snapshot.setEmail(email);
            snapshot.setRoles(roles);
            snapshot.setProvider(provider);
            CustomAuthentication authentication = new CustomAuthentication(snapshot);
            authentication.setAuthenticated(authenticated);
            return authentication;
        }
    }
}