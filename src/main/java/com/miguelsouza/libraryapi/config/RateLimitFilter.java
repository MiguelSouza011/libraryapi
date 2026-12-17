package com.miguelsouza.libraryapi.config;

import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(Ordered.HIGHEST_PRECEDENCE + 100)
public class RateLimitFilter extends OncePerRequestFilter {

    private final RedisRateLimiter limiter;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        ConsumptionProbe probe;
        try {
            // Não confiar em X-Forwarded-For enviado diretamente pelo cliente.
            probe = limiter.bucketFor(request.getRemoteAddr()).tryConsumeAndReturnRemaining(1);
        } catch (RuntimeException exception) {
            // Fail closed: não conceder um limite independente em cada réplica.
            log.warn("Rate limiter indisponível ({})", exception.getClass().getSimpleName());
            writeError(response, 503, "Service Unavailable", "Rate limiter indisponivel.");
            return;
        }

        if (probe.isConsumed()) {
            filterChain.doFilter(request, response);
            return;
        }

        long nanos = probe.getNanosToWaitForRefill();
        long seconds = TimeUnit.NANOSECONDS.toSeconds(nanos);
        if (nanos % TimeUnit.SECONDS.toNanos(1) != 0) {
            seconds++;
        }
        response.setHeader("Retry-After", Long.toString(Math.max(1, seconds)));
        writeError(response, 429, "Too Many Requests", "Limite de requisicoes excedido.");
    }

    private void writeError(HttpServletResponse response, int status, String error, String message)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write("""
                {"status": %d, "error": "%s", "message": "%s"}
                """.formatted(status, error, message));
    }
}
