package com.bhms.gateway.filter;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.common.security.HeaderNames;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

class RequestIdGlobalFilterTest {

  @Test
  void filter_clientSuppliedId_isReplacedByGeneratedId() {
    AtomicReference<ServerWebExchange> forwarded = new AtomicReference<>();
    GatewayFilterChain chain =
        exchange -> {
          forwarded.set(exchange);
          return Mono.empty();
        };
    MockServerWebExchange exchange =
        MockServerWebExchange.from(
            MockServerHttpRequest.get("/api/v1/rooms").header(HeaderNames.REQUEST_ID, "client-id"));

    new RequestIdGlobalFilter().filter(exchange, chain).block();

    String forwardedId = forwarded.get().getRequest().getHeaders().getFirst(HeaderNames.REQUEST_ID);
    assertThat(forwardedId).isNotEqualTo("client-id").isNotBlank();
    assertThat(exchange.getResponse().getHeaders().getFirst(HeaderNames.REQUEST_ID))
        .isEqualTo(forwardedId);
  }
}
