package com.bhms.rental;

import com.bhms.common.security.HeaderNames;
import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.messaging.ContractEventPublisher;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Base for tests that need PostgreSQL: one shared container, tables emptied before each test.
 * property-service is mocked; no real HTTP call leaves the JVM.
 */
@SpringBootTest
@AutoConfigureMockMvc
public abstract class IntegrationTest {

  private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16");

  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void datasource(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
    registry.add("spring.datasource.username", POSTGRES::getUsername);
    registry.add("spring.datasource.password", POSTGRES::getPassword);
  }

  @Autowired protected MockMvc mockMvc;
  @Autowired protected JdbcTemplate jdbcTemplate;
  @MockitoBean protected PropertyGateway propertyGateway;
  @MockitoBean protected ContractEventPublisher eventPublisher;

  @BeforeEach
  void cleanDatabase() {
    jdbcTemplate.execute("TRUNCATE contracts, tenants CASCADE");
  }

  protected static MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder builder) {
    return builder
        .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
        .header(HeaderNames.USER_EMAIL, "admin@example.com")
        .header(HeaderNames.USER_ROLES, "ADMIN");
  }

  protected static MockHttpServletRequestBuilder asTenant(MockHttpServletRequestBuilder builder) {
    return builder
        .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
        .header(HeaderNames.USER_ROLES, "TENANT");
  }
}
