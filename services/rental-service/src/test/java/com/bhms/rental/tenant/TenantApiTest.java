package com.bhms.rental.tenant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.rental.IntegrationTest;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class TenantApiTest extends IntegrationTest {

  private static String body(String idNumber) {
    return "{\"fullName\":\"Nguyen Van A\",\"phone\":\"0901234567\",\"idNumber\":\""
        + idNumber
        + "\",\"email\":\"a@example.com\"}";
  }

  private String createTenant(String idNumber) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                asAdmin(post("/api/v1/tenants"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body(idNumber)))
            .andExpect(status().isCreated())
            .andReturn();
    String location = result.getResponse().getHeader("Location");
    return location.substring(location.lastIndexOf('/') + 1);
  }

  @Test
  void create_validBody_returns201WithLocation() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/tenants"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("012345678901")))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.fullName").value("Nguyen Van A"))
        .andExpect(jsonPath("$.data.userId").value(nullValue()));
  }

  @Test
  void create_duplicateIdNumber_returns409() throws Exception {
    createTenant("012345678901");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/tenants"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(body("012345678901")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("TENANT_ID_NUMBER_DUPLICATED"));
  }

  @Test
  void create_invalidFields_returns400WithDetails() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/tenants"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"\",\"phone\":\"abc\",\"idNumber\":\"12\",\"email\":\"x\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
        .andExpect(jsonPath("$.error.details.length()").value(4));
  }

  @Test
  void list_searchByNameOrIdNumber_filtersResults() throws Exception {
    createTenant("012345678901");
    createTenant("098765432109");

    mockMvc
        .perform(asAdmin(get("/api/v1/tenants")))
        .andExpect(jsonPath("$.data.totalElements").value(2));
    mockMvc
        .perform(asAdmin(get("/api/v1/tenants?q=0987")))
        .andExpect(jsonPath("$.data.totalElements").value(1))
        .andExpect(jsonPath("$.data.content[0].idNumber").value("098765432109"));
  }

  @Test
  void update_partialBody_changesOnlyGivenFields() throws Exception {
    String id = createTenant("012345678901");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/tenants/" + id))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"occupation\":\"Sinh vien\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.occupation").value("Sinh vien"))
        .andExpect(jsonPath("$.data.fullName").value("Nguyen Van A"));
  }

  @Test
  void update_idNumberOfAnotherTenant_returns409() throws Exception {
    createTenant("012345678901");
    String second = createTenant("098765432109");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/tenants/" + second))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"idNumber\":\"012345678901\"}"))
        .andExpect(status().isConflict());
  }

  @Test
  void delete_existingTenant_softDeletesAndFreesIdNumber() throws Exception {
    String id = createTenant("012345678901");

    mockMvc.perform(asAdmin(delete("/api/v1/tenants/" + id))).andExpect(status().isNoContent());
    mockMvc.perform(asAdmin(get("/api/v1/tenants/" + id))).andExpect(status().isNotFound());

    Integer rows =
        jdbcTemplate.queryForObject(
            "SELECT count(*) FROM tenants WHERE id = ?::uuid AND deleted_at IS NOT NULL",
            Integer.class,
            id);
    assertThat(rows).isEqualTo(1);
    createTenant("012345678901");
  }

  @Test
  void get_unknownId_returns404() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/tenants/" + UUID.randomUUID())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("TENANT_NOT_FOUND"));
  }

  @Test
  void list_asTenant_returns403() throws Exception {
    mockMvc.perform(asTenant(get("/api/v1/tenants"))).andExpect(status().isForbidden());
  }
}
