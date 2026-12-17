package com.miguelsouza.libraryapi.security;

import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.model.enums.AuthProvider;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.JdkSerializationRedisSerializer;
import org.springframework.security.core.context.SecurityContextImpl;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SessionAuthenticationTest {

    @Test
    void deveSerializarContextoSemSenhaOuEntidadeJpa() {
        var usuario = new Usuario();
        usuario.setId(UUID.randomUUID());
        usuario.setLogin("google_123");
        usuario.setEmail("test@example.com");
        usuario.setRoles(List.of("OPERADOR"));
        usuario.setProvider(AuthProvider.GOOGLE);
        usuario.setSenha("hash-que-nao-deve-ser-serializado");

        var serializer = new JdkSerializationRedisSerializer();
        byte[] raw = serializer.serialize(new SecurityContextImpl(new CustomAuthentication(usuario)));

        assertThat(new String(raw, StandardCharsets.ISO_8859_1))
                .doesNotContain("hash-que-nao-deve-ser-serializado", Usuario.class.getName());

        var restored = (SecurityContextImpl) serializer.deserialize(raw);
        var auth = (CustomAuthentication) restored.getAuthentication();
        assertThat(auth.isAuthenticated()).isTrue();
        assertThat(auth.getUsuario().getId()).isEqualTo(usuario.getId());
        assertThat(auth.getUsuario().getSenha()).isNull();
        assertThat(auth.getUsuario().getProvider()).isEqualTo(AuthProvider.GOOGLE);
        assertThat(auth.getName()).isEqualTo(usuario.getLogin());
        assertThat(auth.getAuthorities()).extracting("authority").containsExactly("ROLE_OPERADOR");
    }

    @Test
    void naoDeveReautenticarContextoInvalidado() {
        var usuario = new Usuario();
        usuario.setRoles(List.of("OPERADOR"));
        var auth = new CustomAuthentication(usuario);
        auth.setAuthenticated(false);

        var serializer = new JdkSerializationRedisSerializer();
        var restored = (CustomAuthentication) serializer.deserialize(serializer.serialize(auth));
        assertThat(restored.isAuthenticated()).isFalse();
    }
}
