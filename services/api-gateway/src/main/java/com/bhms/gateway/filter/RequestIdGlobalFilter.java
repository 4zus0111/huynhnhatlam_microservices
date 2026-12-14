package com.bhms.gateway.filter;

import com.bhms.common.security.HeaderNames;
import java.util.UUID;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/** Always generates a fresh {@code X-Request-Id}; a client-supplied value is never trusted. */
@Component
public class RequestIdGlobalFilter implements GlobalFilter, Ordered {

  public static final String ATTRIBUTE = "bhms.requestId";

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
    String requestId = UUID.randomUUID().toString();
    ServerHttpRequest request =
        exchange.getRequest().mutate().headers(h -> h.set(HeaderNames.REQUEST_ID, requestId)).build();
    exchange.getAttributes().put(ATTRIBUTE, requestId);
    exchange.getResponse().getHeaders().set(HeaderNames.REQUEST_ID, requestId);
    return chain.filter(exchange.mutate().request(request).build());
  }

  @Override
  public int getOrder() {
    return Ordered.HIGHEST_PRECEDENCE;
  }
}
