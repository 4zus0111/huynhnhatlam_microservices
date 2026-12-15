package com.bhms.property.property;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.property.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PropertyReadApiTest extends IntegrationTest {

  @Test
  void list_asAdmin_returnsPagedProperties() throws Exception {
    saveProperty("NT01");
    saveProperty("NT02");

    mockMvc
        .perform(asAdmin(get("/api/v1/properties")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.success").value(true))
        .andExpect(jsonPath("$.data.totalElements").value(2))
        .andExpect(jsonPath("$.data.content[0].code").value("NT01"));
  }

  @Test
  void list_sizeOne_returnsFirstPageOfTwo() throws Exception {
    saveProperty("NT01");
    saveProperty("NT02");

    mockMvc
        .perform(asAdmin(get("/api/v1/properties?page=0&size=1")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.content.length()").value(1))
        .andExpect(jsonPath("$.data.totalPages").value(2));
  }

  @Test
  void get_existingId_returnsProperty() throws Exception {
    Property property = saveProperty("NT01");

    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + property.getId())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value("Nha tro NT01"))
        .andExpect(jsonPath("$.data.electricityUnitPrice").value(3500));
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
        .perform(asTenant(get("/api/v1/properties")))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
  }
}
