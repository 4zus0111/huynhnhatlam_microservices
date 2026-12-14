package com.bhms.common.web.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.common.security.HeaderNames;
import jakarta.servlet.ServletException;
import java.io.IOException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class GatewayHeaderAuthenticationFilterTest {

  private final GatewayHeaderAuthenticationFilter filter = new GatewayHeaderAuthenticationFilter();

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void doFilter_validHeaders_buildsAuthenticationWithRoles() throws ServletException, IOException {
    UUID userId = UUID.randomUUID();
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HeaderNames.USER_ID, userId.toString());
    request.addHeader(HeaderNames.USER_EMAIL, "a@example.com");
    request.addHeader(HeaderNames.USER_ROLES, "ADMIN, TENANT");

    filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

    CurrentUser user = SecurityUtils.requireCurrentUser();
    assertThat(user.id()).isEqualTo(userId);
    assertThat(user.email()).isEqualTo("a@example.com");
    assertThat(user.isAdmin()).isTrue();
    assertThat(user.hasRole("TENANT")).isTrue();
  }

  @Test
  void doFilter_noHeaders_leavesContextEmpty() throws ServletException, IOException {
    filter.doFilter(
        new MockHttpServletRequest(), new MockHttpServletResponse(), new MockFilterChain());

    assertThat(SecurityUtils.currentUser()).isEmpty();
  }

  @Test
  void doFilter_invalidUserId_leavesContextEmpty() throws ServletException, IOException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HeaderNames.USER_ID, "not-a-uuid");
    request.addHeader(HeaderNames.USER_ROLES, "ADMIN");

    filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

    assertThat(SecurityUtils.currentUser()).isEmpty();
  }

  @Test
  void doFilter_missingRoles_leavesContextEmpty() throws ServletException, IOException {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.addHeader(HeaderNames.USER_ID, UUID.randomUUID().toString());

    filter.doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

    assertThat(SecurityUtils.currentUser()).isEmpty();
  }
}
