package com.bhms.common.web.security;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.security.HeaderNames;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Guards {@code /internal/**}: requires {@code X-Internal-Api-Key} to equal the configured key.
 * Fails closed when no key is configured.
 */
public class InternalApiKeyFilter extends OncePerRequestFilter {

  public static final String INTERNAL_ROLE = "INTERNAL";
  private static final String INTERNAL_PATH_PREFIX = "/internal/";

  private final String expectedKey;
  private final JsonErrorWriter errorWriter;

  public InternalApiKeyFilter(String expectedKey, JsonErrorWriter errorWriter) {
    this.expectedKey = expectedKey;
    this.errorWriter = errorWriter;
  }

  @Override
  protected boolean shouldNotFilter(HttpServletRequest request) {
    String path = request.getRequestURI();
    return !(path.startsWith(INTERNAL_PATH_PREFIX) || path.equals("/internal"));
  }

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    if (!isValid(request.getHeader(HeaderNames.INTERNAL_API_KEY))) {
      errorWriter.write(response, CommonErrorCode.UNAUTHENTICATED);
      return;
    }
    SecurityContext context = SecurityContextHolder.createEmptyContext();
    context.setAuthentication(
        UsernamePasswordAuthenticationToken.authenticated(
            "internal", null, List.of(new SimpleGrantedAuthority("ROLE_" + INTERNAL_ROLE))));
    SecurityContextHolder.setContext(context);
    chain.doFilter(request, response);
  }

  private boolean isValid(String provided) {
    if (!StringUtils.hasText(expectedKey) || provided == null) {
      return false;
    }
    return MessageDigest.isEqual(
        expectedKey.getBytes(StandardCharsets.UTF_8), provided.getBytes(StandardCharsets.UTF_8));
  }
}
