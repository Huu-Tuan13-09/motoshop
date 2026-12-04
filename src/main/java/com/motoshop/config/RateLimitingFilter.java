package com.motoshop.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.motoshop.dto.ApiErrorResponse;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Filter gioi han tan suat truy cap (Rate Limiting) chong brute-force va spam API.
 * Dung Redis atomic counter khi bat Redis, hoac Caffeine sliding-window khi chay dev/test.
 */
@Component
public class RateLimitingFilter extends OncePerRequestFilter {

    private final ObjectMapper objectMapper;
    private final StringRedisTemplate redisTemplate;
    private final boolean redisEnabled;
    private final int authMaxRequests;
    private final int authWindowSeconds;
    private final int apiMaxRequests;
    private final int apiWindowSeconds;

    private final Cache<String, AtomicInteger> authBuckets;
    private final Cache<String, AtomicInteger> apiBuckets;

    public RateLimitingFilter(
            ObjectMapper objectMapper,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider,
            @Value("${spring.cache.type:caffeine}") String cacheType,
            @Value("${motoshop.rate-limit.auth-max-requests:30}") int authMaxRequests,
            @Value("${motoshop.rate-limit.auth-window-seconds:60}") int authWindowSeconds,
            @Value("${motoshop.rate-limit.api-max-requests:240}") int apiMaxRequests,
            @Value("${motoshop.rate-limit.api-window-seconds:60}") int apiWindowSeconds) {
        this.objectMapper = objectMapper;
        this.redisTemplate = redisTemplateProvider.getIfAvailable();
        this.redisEnabled = "redis".equalsIgnoreCase(cacheType) && this.redisTemplate != null;
        this.authMaxRequests = authMaxRequests;
        this.authWindowSeconds = authWindowSeconds;
        this.apiMaxRequests = apiMaxRequests;
        this.apiWindowSeconds = apiWindowSeconds;

        this.authBuckets = Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(authWindowSeconds, TimeUnit.SECONDS)
                .build();
        this.apiBuckets = Caffeine.newBuilder()
                .maximumSize(20_000)
                .expireAfterWrite(apiWindowSeconds, TimeUnit.SECONDS)
                .build();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String path = request.getRequestURI();
        boolean isAuthRoute = path.startsWith("/api/v1/auth/");
        int maxRequests = isAuthRoute ? authMaxRequests : apiMaxRequests;
        int windowSeconds = isAuthRoute ? authWindowSeconds : apiWindowSeconds;
        String bucketGroup = isAuthRoute ? "auth" : "api";
        String clientIp = resolveClientIp(request);
        String key = "rl:" + bucketGroup + ":" + clientIp;

        long count = incrementAndGet(key, windowSeconds, isAuthRoute ? authBuckets : apiBuckets);
        if (count > maxRequests) {
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(windowSeconds));
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            ApiErrorResponse body = new ApiErrorResponse(
                    HttpStatus.TOO_MANY_REQUESTS.value(),
                    "TOO_MANY_REQUESTS",
                    "Quá nhiều yêu cầu trong thời gian ngắn. Vui lòng thử lại sau " + windowSeconds + " giây.",
                    path
            );
            response.getWriter().write(objectMapper.writeValueAsString(body));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private long incrementAndGet(String key, int windowSeconds, Cache<String, AtomicInteger> localCache) {
        if (redisEnabled) {
            try {
                Long val = redisTemplate.opsForValue().increment(key);
                if (val != null && val == 1L) {
                    redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
                }
                return val != null ? val : 1L;
            } catch (RuntimeException ignored) {
                // Fallback neu Redis tam gian doan
            }
        }
        AtomicInteger counter = localCache.get(key, k -> new AtomicInteger(0));
        return counter != null ? counter.incrementAndGet() : 1L;
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
