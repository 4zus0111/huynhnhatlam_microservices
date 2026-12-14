package com.bhms.gateway.filter;

import com.bhms.common.api.ApiError;
import com.bhms.common.api.ApiResponse;
import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.security.HeaderNames;
import com.bhms.gateway.config.JwtProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * Verifies the access token, strips every client-sent {@code X-User-*} (and internal key) header,
 * and injects the trusted identity headers for downstream services.
 */
@Component
public class JwtAuthenticationGlobalFilter implements GlobalFilter, Ordered {

  private static final String BEARER = "Bearer ";
  private static final String EXPECTED_ALGORITHM = "HS256";

  /** Public endpoints (all POST). Everything else requires a valid token. */
  private static final Set<String> PUBLIC_POST_PATHS =
      Set.of(
          "/api/v1/auth/login",
          "/api/v1/auth/google",
          "/api/v1/auth/refresh",
          "/api/v1/auth/forgot-password",
          "/api/v1/auth/reset-password");

  private final JwtParser parser;
  private final ObjectMapper objectMapper;

  public JwtAuthenticationGlobalFilter(JwtProperties properties, ObjectMapper objectMapper) {
    this.parser = Jwts.parser().verifyWith(signingKey(properties.secret())).build();
    this.objectMapper = objectMapper;
  }

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    ServerHttpRequest request = exchange.getRequest();

    if (isPublic(request)) {
      return chain.filter(withRequest(exchange, stripped(request).build()));
    }

    String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (authorization == null || !authorization.regionMatches(true, 0, BEARER, 0, BEARER.length())) {
      return unauthorized(exchange);
    }

    Claims claims;
    try {
      Jws<Claims> jws = parser.parseSignedClaims(authorization.substring(BEARER.length()).trim());
      if (!EXPECTED_ALGORITHM.equals(jws.getHeader().getAlgorithm())) {
        return unauthorized(exchange);
      }
      claims = jws.getPayload();
    } catch (JwtException | IllegalArgumentException ex) {
      return unauthorized(exchange);
    }

    String userId = claims.getSubject();
    List<String> roles = rolesOf(claims);
    if (!isUuid(userId) || roles.isEmpty()) {
      return unauthorized(exchange);
    }

    String email = claims.get("email", String.class);
    ServerHttpRequest.Builder builder = stripped(request);
    builder.headers(
        headers -> {
          headers.set(HeaderNames.USER_ID, userId);
          if (StringUtils.hasText(email)) {
            headers.set(HeaderNames.USER_EMAIL, email);
          }
          headers.set(HeaderNames.USER_ROLES, String.join(",", roles));
        });
    return chain.filter(withRequest(exchange, builder.build()));
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE + 1;
  }

  private static SecretKey signingKey(String secret) {
    if (!StringUtils.hasText(secret)) {
      throw new IllegalStateException("bhms.jwt.secret (env JWT_SECRET) must be configured.");
    }
    byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
    if (bytes.length < 32) {
      throw new IllegalStateException("bhms.jwt.secret must be at least 32 bytes.");
    }
    return Keys.hmacShaKeyFor(bytes);
  }

  private static boolean isPublic(ServerHttpRequest request) {
    return request.getMethod() == HttpMethod.POST
        && PUBLIC_POST_PATHS.contains(request.getPath().pathWithinApplication().value());
  }

  private static ServerHttpRequest.Builder stripped(ServerHttpRequest request) {
    return request
        .mutate()
        .headers(
            headers -> {
              for (String name : new ArrayList<>(headers.keySet())) {
                if (name.regionMatches(
                        true, 0, HeaderNames.USER_HEADER_PREFIX, 0, HeaderNames.USER_HEADER_PREFIX.length())
                    || name.equalsIgnoreCase(HeaderNames.INTERNAL_API_KEY)) {
                  headers.remove(name);
                }
              }
            });
  }

  private static ServerWebExchange withRequest(ServerWebExchange exchange, ServerHttpRequest request) {
    return exchange.mutate().request(request).build();
  }

  private static List<String> rolesOf(Claims claims) {
    Object raw = claims.get("roles");
    if (raw instanceof Collection<?> values) {
      return values.stream()
          .filter(String.class::isInstance)
          .map(String.class::cast)
          .filter(StringUtils::hasText)
          .toList();
    }
    return List.of();
  }

  private static boolean isUuid(String value) {
    try {
      UUID.fromString(value);
      return true;
    } catch (IllegalArgumentException | NullPointerException ex) {
      return false;
    }
  }

  private Mono<Void> unauthorized(ServerWebExchange exchange) {
    ServerHttpResponse response = exchange.getResponse();
    response.setStatusCode(HttpStatus.UNAUTHORIZED);
    response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
    String traceId = exchange.getAttribute(RequestIdGlobalFilter.ATTRIBUTE);
    ApiResponse<Void> body =
        ApiResponse.failure(
            ApiError.of(
                CommonErrorCode.UNAUTHENTICATED.code(),
                CommonErrorCode.UNAUTHENTICATED.defaultMessage()),
            traceId);
    try {
      byte[] bytes = objectMapper.writeValueAsBytes(body);
      return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));
    } catch (JsonProcessingException ex) {
      return response.setComplete();
    }
  }
}
