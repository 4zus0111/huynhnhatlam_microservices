package com.bhms.property.property;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.property.IntegrationTest;
import com.bhms.property.room.RoomStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;

class PropertyCrudApiTest extends IntegrationTest {

  private static final String VALID_BODY =
      """
      {"code":"NT09","name":"Nha tro Moi","address":"1 Tran Phu","electricityUnitPrice":3500,"waterUnitPrice":15000}
      """;

  @Autowired private JdbcTemplate jdbc;

  @Test
  void create_validBody_returns201WithLocation() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.code").value("NT09"))
        .andExpect(jsonPath("$.data.id").isNotEmpty());
    assertThat(propertyRepository.existsByCode("NT09")).isTrue();
  }

  @Test
  void create_duplicateCode_returns409() throws Exception {
    saveProperty("NT09");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("PROPERTY_CODE_DUPLICATED"));
  }

  @Test
  void create_missingFields_returns400WithFieldDetails() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"\",\"electricityUnitPrice\":-1}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.error.details").isNotEmpty());
  }

  @Test
  void update_partialBody_changesOnlyGivenFields() throws Exception {
    Property property = saveProperty("NT01");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/properties/" + property.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Ten moi\",\"waterUnitPrice\":20000}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.name").value("Ten moi"))
        .andExpect(jsonPath("$.data.waterUnitPrice").value(20000))
        .andExpect(jsonPath("$.data.code").value("NT01"))
        .andExpect(jsonPath("$.data.electricityUnitPrice").value(3500));
  }

  @Test
  void update_codeOfAnotherProperty_returns409() throws Exception {
    saveProperty("NT01");
    Property second = saveProperty("NT02");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/properties/" + second.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"NT01\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("PROPERTY_CODE_DUPLICATED"));
  }

  @Test
  void delete_propertyWithFreeRooms_softDeletesPropertyAndRooms() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(asAdmin(delete("/api/v1/properties/" + property.getId())))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + property.getId())))
        .andExpect(status().isNotFound());
    Integer stillInTable =
        jdbc.queryForObject(
            "SELECT count(*) FROM properties WHERE id = ? AND deleted_at IS NOT NULL",
            Integer.class,
            property.getId());
    Integer roomsMarked =
        jdbc.queryForObject(
            "SELECT count(*) FROM rooms WHERE property_id = ? AND deleted_at IS NOT NULL",
            Integer.class,
            property.getId());
    assertThat(stillInTable).isEqualTo(1);
    assertThat(roomsMarked).isEqualTo(1);
  }

  @Test
  void delete_propertyWithOccupiedRoom_returns409() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P101", RoomStatus.OCCUPIED);

    mockMvc
        .perform(asAdmin(delete("/api/v1/properties/" + property.getId())))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("PROPERTY_HAS_OCCUPIED_ROOMS"));
  }

  @Test
  void create_asTenant_returns403() throws Exception {
    mockMvc
        .perform(
            asTenant(post("/api/v1/properties"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isForbidden());
  }
}
