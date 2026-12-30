// ==========================================================================
// GATEWAY JWT VALIDATION & HEADER FORWARDING FILTER
// Validates Bearer tokens at the edge and forwards trusted user claims
// ==========================================================================
package com.busreservation.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private static final Logger LOG = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    // Public path prefixes allowed without JWT
    private static final List<String> PUBLIC_PREFIXES = List.of(
            "/api/auth/",
            "/actuator/",
            "/v3/api-docs",
            "/swagger-ui"
    );

    // Public read-only endpoints for bus/route browsing and seat map checks
    private static final List<String> PUBLIC_GET_PREFIXES = List.of(
            "/api/routes",
            "/api/schedules",
            "/api/buses",
            "/api/operators",
            "/api/amenities",
            "/api/bookings/schedule/"
    );

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        // Allow CORS preflight requests through untouched
        if (HttpMethod.OPTIONS.equals(method)) {
            return chain.filter(exchange);
        }

        // Bypass JWT check for explicitly public routes
        if (isPublicPath(path, method)) {
            return chain.filter(exchange);
        }

        // Extract and validate Bearer token header
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            LOG.warn("[GATEWAY] Missing Bearer token for {} {}", method, path);
            return writeError(exchange.getResponse(), HttpStatus.UNAUTHORIZED, "Missing or invalid Authorization header");
        }

        String token = authHeader.substring(7).trim();
        try {
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            Claims claims = Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            // Forward verified identity claims downstream
            String userEmail = claims.getSubject();
            String userRole = String.valueOf(claims.getOrDefault("role", "PASSENGER"));
            String userId = String.valueOf(claims.getOrDefault("userId", ""));

            ServerHttpRequest mutated = request.mutate()
                    .header("X-User-Email", userEmail)
                    .header("X-User-Role", userRole)
                    .header("X-User-Id", userId)
                    .build();

            return chain.filter(exchange.mutate().request(mutated).build());
        } catch (Exception ex) {
            LOG.warn("[GATEWAY] Invalid JWT for {} {}: {}", method, path, ex.getMessage());
            return writeError(exchange.getResponse(), HttpStatus.UNAUTHORIZED, "Invalid or expired JWT token");
        }
    }

    // Check whether request path and method are accessible without authentication
    private boolean isPublicPath(String path, HttpMethod method) {
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.startsWith(prefix)) {
                return true;
            }
        }
        if (HttpMethod.GET.equals(method)) {
            for (String prefix : PUBLIC_GET_PREFIXES) {
                if (path.startsWith(prefix)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Write standardized JSON ApiResponse error payload
    private Mono<Void> writeError(ServerHttpResponse response, HttpStatus status, String message) {
        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("status", status.value());
        body.put("message", message);
        body.put("data", null);

        byte[] bytes;
        try {
            bytes = MAPPER.writeValueAsBytes(body);
        } catch (JsonProcessingException ex) {
            LOG.error("[GATEWAY] Failed to serialize error payload: {}", ex.getMessage());
            bytes = ("{\"status\":" + status.value() + ",\"message\":\"" + message + "\",\"data\":null}")
                    .getBytes(StandardCharsets.UTF_8);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1;
    }
}
