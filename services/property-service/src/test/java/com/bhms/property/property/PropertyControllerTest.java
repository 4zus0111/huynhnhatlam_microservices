package com.bhms.property.property;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.common.security.HeaderNames;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
public class PropertyControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void list_asAdmin_returnsPagedProperties() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.totalElements").value(2))
        .andExpect(jsonPath("$.data.content[0].code").value("NT01"));
  }

  @Test
  void list_sizeOne_returnsFirstPageOfTwo() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties?page=0&size=1")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content.length()").value(1))
        .andExpect(jsonPath("$.data.totalPages").value(2));
  }

  @Test
  void get_existingId_returnsProperty() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + PropertyRepository.NT01_ID)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value("Nha tro Hoa Mai"));
  }

  @Test
  void get_unknownId_returns404WithErrorCode() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + UUID.randomUUID())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.success").value(false))
        .andExpect(jsonPath("$.error.code").value("PROPERTY_NOT_FOUND"));
  }

  @Test
  void list_withoutIdentityHeaders_returns401() throws Exception {
    mockMvc.perform(get("/api/v1/properties")).andExpect(status().isUnauthorized());
  }

  @Test
  void list_asTenant_returns403() throws Exception {
    mockMvc
        .perform(
            get("/api/v1/properties")
                .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
                .header(HeaderNames.USER_ROLES, "TENANT"))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
  }

  public static MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder builder) {
    return builder
        .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
        .header(HeaderNames.USER_EMAIL, "admin@example.com")
        .header(HeaderNames.USER_ROLES, "ADMIN");
  }
}
