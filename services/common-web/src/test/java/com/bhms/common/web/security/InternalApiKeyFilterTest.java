package com.bhms.common.web.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.common.security.HeaderNames;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import java.io.IOException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

class InternalApiKeyFilterTest {

  private final JsonErrorWriter writer = new JsonErrorWriter(new ObjectMapper());

  @AfterEach
  void clearContext() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void doFilter_validKeyOnInternalPath_continuesWithInternalRole()
      throws ServletException, IOException {
    InternalApiKeyFilter filter = new InternalApiKeyFilter("secret", writer);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/internal/rooms/1");
    request.setRequestURI("/internal/rooms/1");
    request.addHeader(HeaderNames.INTERNAL_API_KEY, "secret");
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(chain.getRequest()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication().getAuthorities())
        .extracting(Object::toString)
        .containsExactly("ROLE_INTERNAL");
  }

  @Test
  void doFilter_wrongKeyOnInternalPath_returns401() throws ServletException, IOException {
    InternalApiKeyFilter filter = new InternalApiKeyFilter("secret", writer);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/internal/rooms/1");
    request.setRequestURI("/internal/rooms/1");
    request.addHeader(HeaderNames.INTERNAL_API_KEY, "nope");
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(response.getStatus()).isEqualTo(401);
    assertThat(response.getContentAsString()).contains("UNAUTHENTICATED");
    assertThat(chain.getRequest()).isNull();
  }

  @Test
  void doFilter_blankConfiguredKey_rejectsEvenEmptyHeader() throws ServletException, IOException {
    InternalApiKeyFilter filter = new InternalApiKeyFilter("", writer);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/internal/users");
    request.setRequestURI("/internal/users");
    request.addHeader(HeaderNames.INTERNAL_API_KEY, "");
    MockHttpServletResponse response = new MockHttpServletResponse();

    filter.doFilter(request, response, new MockFilterChain());

    assertThat(response.getStatus()).isEqualTo(401);
  }

  @Test
  void doFilter_publicPath_isNotChecked() throws ServletException, IOException {
    InternalApiKeyFilter filter = new InternalApiKeyFilter("secret", writer);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/rooms");
    request.setRequestURI("/api/v1/rooms");
    MockHttpServletResponse response = new MockHttpServletResponse();
    MockFilterChain chain = new MockFilterChain();

    filter.doFilter(request, response, chain);

    assertThat(chain.getRequest()).isNotNull();
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }
}
