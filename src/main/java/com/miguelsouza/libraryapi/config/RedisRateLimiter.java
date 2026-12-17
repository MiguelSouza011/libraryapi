package com.miguelsouza.libraryapi.config;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RedisRateLimiter {

    private final ProxyManager<String> proxyManager;
    private final BucketConfiguration configuration;
    private final String prefix;

    public RedisRateLimiter(ProxyManager<String> proxyManager,
                            @Value("${app.rate-limit.requests:60}") long requests,
                            @Value("${app.rate-limit.window-seconds:60}") long windowSeconds) {
        if (requests <= 0 || windowSeconds <= 0) {
            throw new IllegalArgumentException("Rate limit deve ser positivo");
        }
        this.proxyManager = proxyManager;
        this.configuration = BucketConfiguration.builder()
                .addLimit(limit -> limit.capacity(requests)
                        .refillIntervally(requests, Duration.ofSeconds(windowSeconds)))
                .build();
        // Separar configurações diferentes evita reutilizar buckets com uma política antiga.
        this.prefix = "libraryapi:rate:v1:" + requests + ":" + windowSeconds + ":";
    }

    public Bucket bucketFor(String ip) {
        return proxyManager.getProxy(prefix + ip, () -> configuration);
    }
}
