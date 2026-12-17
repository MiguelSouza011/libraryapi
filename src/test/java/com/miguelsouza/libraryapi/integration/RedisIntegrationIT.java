package com.miguelsouza.libraryapi.integration;

import com.miguelsouza.libraryapi.config.CatalogCacheConfig;
import com.miguelsouza.libraryapi.config.RedisRateLimitConfig;
import com.miguelsouza.libraryapi.config.RedisRateLimiter;
import com.miguelsouza.libraryapi.dto.AutorDTO;
import com.miguelsouza.libraryapi.dto.CatalogPages;
import com.miguelsouza.libraryapi.model.Usuario;
import com.miguelsouza.libraryapi.security.CustomAuthentication;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.security.core.context.SecurityContextImpl;
import org.springframework.session.data.redis.RedisSessionRepository;
import org.springframework.session.Session;
import org.springframework.session.SessionRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class RedisIntegrationIT {

    @Test
    void duasInstanciasDevemConsumirOMesmoBucket() {
        var config = new RedisRateLimitConfig();
        var clientA = config.bucket4jRedisClient("redis://localhost:6379");
        var clientB = config.bucket4jRedisClient("redis://localhost:6379");
        try (var a = config.bucket4jConnection(clientA); var b = config.bucket4jConnection(clientB)) {
            var first = new RedisRateLimiter(config.rateLimitProxyManager(a), 3, 60);
            var second = new RedisRateLimiter(config.rateLimitProxyManager(b), 3, 60);
            String client = UUID.randomUUID().toString();

            assertThat(first.bucketFor(client).tryConsume(2)).isTrue();
            assertThat(second.bucketFor(client).tryConsume(1)).isTrue();
            assertThat(first.bucketFor(client).tryConsume(1)).isFalse();
            assertThat(second.bucketFor(UUID.randomUUID().toString()).tryConsume(1)).isTrue();
        } finally {
            clientA.shutdown();
            clientB.shutdown();
        }
    }

    @Test
    void deveCompartilharCacheTipadoEInvalidarEntreInstancias() {
        var factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        try {
            var config = new CatalogCacheConfig();
            var first = config.cacheManager(factory);
            var second = config.cacheManager(factory);
            first.afterPropertiesSet();
            second.afterPropertiesSet();
            String key = UUID.randomUUID().toString();
            var dto = new AutorDTO(UUID.randomUUID(), "Autor", LocalDate.of(1980, 1, 1), "Brasileira");
            var pagina = new CatalogPages.Autores(List.of(dto), 1);
            var cacheA = first.getCache(CatalogCacheConfig.AUTORES);
            var cacheB = second.getCache(CatalogCacheConfig.AUTORES);
            cacheA.put(key, pagina);
            assertThat(cacheB.get(key, CatalogPages.Autores.class)).isEqualTo(pagina);
            cacheA.evict(key);
            assertThat(cacheB.get(key)).isNull();
        } finally {
            factory.destroy();
        }
    }

    @Test
    void deveRecuperarSessaoEmOutroRepositorioEInvalidarLogout() {
        var factory = new LettuceConnectionFactory("localhost", 6379);
        factory.afterPropertiesSet();
        try {
            var template = new RedisTemplate<String, Object>();
            template.setConnectionFactory(factory);
            template.setKeySerializer(new StringRedisSerializer());
            template.setHashKeySerializer(new StringRedisSerializer());
            template.afterPropertiesSet();

            var repoA = new RedisSessionRepository(template);
            var repoB = new RedisSessionRepository(template);
            String namespace = "libraryapi:it:" + UUID.randomUUID();
            repoA.setRedisKeyNamespace(namespace);
            repoB.setRedisKeyNamespace(namespace);

            assertSessionRoundTrip(repoA, repoB);
        } finally {
            factory.destroy();
        }
    }

    private <S extends Session> void assertSessionRoundTrip(SessionRepository<S> repoA,
                                                             SessionRepository<S> repoB) {
        var session = repoA.createSession();
        session.setMaxInactiveInterval(Duration.ofMinutes(30));
        var user = new Usuario();
        user.setId(UUID.randomUUID());
        user.setLogin("google_test");
        user.setRoles(List.of("OPERADOR"));
        session.setAttribute("SPRING_SECURITY_CONTEXT", new SecurityContextImpl(new CustomAuthentication(user)));
        repoA.save(session);

        var restored = repoB.findById(session.getId());
        assertThat(restored).isNotNull();
        SecurityContextImpl context = restored.getAttribute("SPRING_SECURITY_CONTEXT");
        assertThat(context.getAuthentication().getName()).isEqualTo("google_test");
        assertThat(restored.getMaxInactiveInterval()).isEqualTo(Duration.ofMinutes(30));

        repoB.deleteById(session.getId());
        assertThat(repoA.findById(session.getId())).isNull();
    }
}
