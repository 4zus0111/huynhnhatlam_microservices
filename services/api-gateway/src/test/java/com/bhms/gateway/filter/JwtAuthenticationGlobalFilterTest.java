package com.bhms.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.common.security.HeaderNames;
import com.bhms.gateway.config.JwtProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import javax.crypto.SecretKey;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class JwtAuthenticationGlobalFilterTest {

  private static final String SECRET = "test-secret-test-secret-test-secret-123";
  private static final SecretKey KEY = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));

  private final JwtAuthenticationGlobalFilter filter =
      new JwtAuthenticationGlobalFilter(new JwtProperties(SECRET), new ObjectMapper());
  private final AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
  private final GatewayFilterChain chain =
      exchange -> {
        forwarded.set(exchange);
        return Mono.empty();
      };

  @Test
  void filter_validToken_injectsTrustedHeadersAndDropsSpoofedOnes() {
    String userId = UUID.randomUUID().toString();
    MockServerWebExchange exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/rooms")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token(userId, Duration.ofMinutes(5), KEY))
                .header(HeaderNames.USER_ROLES, "ADMIN,EVIL")
                .header("x-user-extra", "spoofed")
                .header(HeaderNames.INTERNAL_API_KEY, "spoofed"));

    filter.filter(exchange, chain).block();

    HttpHeaders headers = forwarded.get().getRequest().getHeaders();
    assertThat(headers.getFirst(HeaderNames.USER_ID)).isEqualTo(userId);
    assertThat(headers.getFirst(HeaderNames.USER_EMAIL)).isEqualTo("a@example.com");
    assertThat(headers.getFirst(HeaderNames.USER_ROLES)).isEqualTo("TENANT");
    assertThat(headers.containsKey("x-user-extra")).isFalse();
    assertThat(headers.containsKey(HeaderNames.INTERNAL_API_KEY)).isFalse();
  }

  @Test
  void filter_missingToken_returns401WithEnvelope() {
    MockServerWebExchange exchange =
        MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/rooms"));

    filter.filter(exchange, chain).block();

    assertThat(forwarded.get()).isNull();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    assertThat(exchange.getResponse().getBodyAsString().block()).contains("UNAUTHENTICATED");
  }

  @Test
  void filter_expiredToken_returns401() {
    MockServerWebExchange exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/rooms")
                .header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + token(UUID.randomUUID().toString(), Duration.ofMinutes(-5), KEY)));

    filter.filter(exchange, chain).block();

    assertThat(forwarded.get()).isNull();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void filter_tokenSignedWithOtherKey_returns401() {
    SecretKey other =
        Keys.hmacShaKeyFor("another-secret-another-secret-another-1".getBytes(StandardCharsets.UTF_8));
    MockServerWebExchange exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/rooms")
                .header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + token(UUID.randomUUID().toString(), Duration.ofMinutes(5), other)));

    filter.filter(exchange, chain).block();

    assertThat(forwarded.get()).isNull();
    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  @Test
  void filter_publicLoginPath_passesWithoutTokenAndStripsUserHeaders() {
    MockServerWebExchange exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.post("/api/v1/auth/login").header(HeaderNames.USER_ID, "spoofed"));

    filter.filter(exchange, chain).block();

    assertThat(forwarded.get()).isNotNull();
    assertThat(forwarded.get().getRequest().getHeaders().containsKey(HeaderNames.USER_ID)).isFalse();
  }

  @Test
  void filter_getOnPublicPathName_stillRequiresToken() {
    MockServerWebExchange exchange =
        MockServerWebExchange.from(MockServerHttpRequest.get("/api/v1/auth/login"));

    filter.filter(exchange, chain).block();

    assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
  }

  private static String token(String subject, Duration ttl, SecretKey key) {
    Instant now = Instant.now();
    return Jwts.builder()
        .subject(subject)
        .claim("email", "a@example.com")
        .claim("roles", List.of("TENANT"))
        .issuedAt(Date.from(now.minus(Duration.ofMinutes(10))))
        .expiration(Date.from(now.plus(ttl)))
        .signWith(key)
        .compact();
  }
}
