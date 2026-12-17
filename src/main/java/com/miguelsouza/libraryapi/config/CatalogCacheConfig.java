package com.miguelsouza.libraryapi.config;

import com.miguelsouza.libraryapi.dto.AutorDTO;
import com.miguelsouza.libraryapi.dto.CatalogPages;
import com.miguelsouza.libraryapi.dto.PesquisaLivroDTO;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.cache.BatchStrategies;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;

@Configuration
@EnableCaching
public class CatalogCacheConfig {

    public static final String LIVRO = "livro";
    public static final String LIVROS = "livros";
    public static final String AUTOR = "autor";
    public static final String AUTORES = "autores";

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        return RedisCacheManager.builder(
                        RedisCacheWriter.nonLockingRedisCacheWriter(connectionFactory, BatchStrategies.scan(500)))
                .transactionAware()
                .disableCreateOnMissingCache()
                .withInitialCacheConfigurations(Map.of(
                        LIVRO, cacheConfig(PesquisaLivroDTO.class, Duration.ofMinutes(5)),
                        LIVROS, cacheConfig(CatalogPages.Livros.class, Duration.ofMinutes(1)),
                        AUTOR, cacheConfig(AutorDTO.class, Duration.ofMinutes(5)),
                        AUTORES, cacheConfig(CatalogPages.Autores.class, Duration.ofMinutes(1))))
                .build();
    }

    private <T> RedisCacheConfiguration cacheConfig(Class<T> type, Duration ttl) {
        return RedisCacheConfiguration.defaultCacheConfig()
                .computePrefixWith(name -> "libraryapi:cache:v1:" + name + "::")
                .entryTtl(ttl)
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(
                        new JacksonJsonRedisSerializer<>(type)));
    }

    @Bean
    public KeyGenerator catalogSearchKey() {
        return (target, method, params) -> searchKey(params);
    }

    static String searchKey(Object... params) {
        StringBuilder data = new StringBuilder();
        for (Object param : params) {
            if (param instanceof Pageable p) {
                append(data, p.getPageNumber());
                append(data, p.getPageSize());
                append(data, p.getSort().stream().count());
                p.getSort().forEach(order -> {
                    append(data, order.getProperty());
                    append(data, order.getDirection());
                    append(data, order.isIgnoreCase());
                    append(data, order.getNullHandling());
                });
            } else {
                append(data, param);
            }
        }
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(data.toString().getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static void append(StringBuilder target, Object value) {
        if (value == null) {
            target.append("-1:");
        } else {
            String text = value.toString();
            target.append(text.length()).append(':').append(text);
        }
    }
}
