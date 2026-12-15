package com.bhms.property;

import com.bhms.common.security.HeaderNames;
import com.bhms.property.property.Property;
import com.bhms.property.property.PropertyRepository;
import com.bhms.property.room.Room;
import com.bhms.property.room.RoomRepository;
import com.bhms.property.room.RoomStatus;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.containers.PostgreSQLContainer;

/** Base for tests that need PostgreSQL: one shared container, tables emptied before each test. */
@SpringBootTest(properties = "bhms.internal.api-key=test-key")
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
  @Autowired protected PropertyRepository propertyRepository;
  @Autowired protected RoomRepository roomRepository;
  @Autowired private JdbcTemplate jdbcTemplate;

  @BeforeEach
  void cleanDatabase() {
    jdbcTemplate.execute("TRUNCATE room_amenities, rooms, amenities, properties CASCADE");
  }

  protected Property saveProperty(String code) {
    Property property = new Property();
    property.setCode(code);
    property.setName("Nha tro " + code);
    property.setAddress("12 Nguyen Van Cu, Can Tho");
    property.setElectricityUnitPrice(BigDecimal.valueOf(3500));
    property.setWaterUnitPrice(BigDecimal.valueOf(15000));
    return propertyRepository.save(property);
  }

  protected Room saveRoom(Property property, String code, RoomStatus status) {
    Room room = new Room();
    room.setProperty(property);
    room.setCode(code);
    room.setFloor(1);
    room.setBasePrice(BigDecimal.valueOf(1800000));
    room.setMaxOccupants(2);
    room.setStatus(status);
    return roomRepository.save(room);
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
