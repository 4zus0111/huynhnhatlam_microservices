package com.bhms.common.web.security;

import com.bhms.common.security.HeaderNames;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Builds the {@code Authentication} from {@code X-User-*} headers. Services do not parse JWTs: they
 * trust these headers because the gateway strips client-sent copies and services are not published.
 */
public class GatewayHeaderAuthenticationFilter extends OncePerRequestFilter {

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    if (SecurityContextHolder.getContext().getAuthentication() == null) {
      authenticate(request);
    }
    chain.doFilter(request, response);
  }

  private void authenticate(HttpServletRequest request) {
    String rawId = request.getHeader(HeaderNames.USER_ID);
    if (!StringUtils.hasText(rawId)) {
      return;
    }
    UUID userId;
    try {
      userId = UUID.fromString(rawId.trim());
    } catch (IllegalArgumentException ex) {
      return;
    }
    Set<String> roles = parseRoles(request.getHeader(HeaderNames.USER_ROLES));
    if (roles.isEmpty()) {
      return;
    }
    CurrentUser user = new CurrentUser(userId, request.getHeader(HeaderNames.USER_EMAIL), roles);
    List<GrantedAuthority> authorities =
        roles.stream().<GrantedAuthority>map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(user, null, authorities));
    SecurityContextHolder.setContext(context);
  }

  private Set<String> parseRoles(String header) {
    Set<String> roles = new LinkedHashSet<>();
    if (header != null) {
      Arrays.stream(header.split(","))
          .map(String::trim)
          .filter(StringUtils::hasText)
          .forEach(roles::add);
    }
    return roles;
  }
}
