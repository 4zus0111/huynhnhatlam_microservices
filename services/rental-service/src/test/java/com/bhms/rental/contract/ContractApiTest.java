package com.bhms.rental.contract;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.rental.IntegrationTest;
import com.bhms.rental.client.dto.PropertyRoomView;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class ContractApiTest extends IntegrationTest {

  private final UUID roomId = UUID.randomUUID();

  private void roomIs(String status) {
    when(propertyGateway.getRoom(roomId))
        .thenReturn(
            new PropertyRoomView(
                roomId,
                "P101",
                UUID.randomUUID(),
                "NT01",
                "Nha tro Hoa Mai",
                "12 Nguyen Van Cu",
                BigDecimal.valueOf(1800000),
                2,
                status));
  }

  private String createTenant(String idNumber) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                asAdmin(post("/api/v1/tenants"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        "{\"fullName\":\"Nguyen Van A\",\"phone\":\"0901234567\",\"idNumber\":\""
                            + idNumber
                            + "\"}"))
            .andExpect(status().isCreated())
            .andReturn();
    String location = result.getResponse().getHeader("Location");
    return location.substring(location.lastIndexOf('/') + 1);
  }

  private String contractBody(String tenantId, String start, String end) {
    return "{\"roomId\":\""
        + roomId
        + "\",\"primaryTenantId\":\""
        + tenantId
        + "\",\"startDate\":\""
        + start
        + "\",\"endDate\":\""
        + end
        + "\",\"monthlyRent\":1800000,\"depositAmount\":1800000,"
        + "\"initialElectricIndex\":100,\"initialWaterIndex\":20}";
  }

  private String createContract(String tenantId, String start, String end) throws Exception {
    MvcResult result =
        mockMvc
            .perform(
                asAdmin(post("/api/v1/contracts"))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(contractBody(tenantId, start, end)))
            .andExpect(status().isCreated())
            .andReturn();
    String location = result.getResponse().getHeader("Location");
    return location.substring(location.lastIndexOf('/') + 1);
  }

  @Test
  void create_validRequest_returnsDraftWithSnapshotAndContractNo() throws Exception {
    roomIs("AVAILABLE");
    String tenantId = createTenant("012345678901");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contractBody(tenantId, "2026-04-01", "2027-03-31")))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.status").value("DRAFT"))
        .andExpect(jsonPath("$.data.contractNo").value(org.hamcrest.Matchers.matchesPattern("HD-\\d{6}-\\d{4}")))
        .andExpect(jsonPath("$.data.roomCode").value("P101"))
        .andExpect(jsonPath("$.data.propertyName").value("Nha tro Hoa Mai"))
        .andExpect(jsonPath("$.data.primaryTenantName").value("Nguyen Van A"));
  }

  @Test
  void create_roomNotAvailable_returns409() throws Exception {
    roomIs("OCCUPIED");
    String tenantId = createTenant("012345678901");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contractBody(tenantId, "2026-04-01", "2027-03-31")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_NOT_AVAILABLE"));
  }

  @Test
  void create_overlappingPeriod_returns409() throws Exception {
    roomIs("AVAILABLE");
    String tenantId = createTenant("012345678901");
    createContract(tenantId, "2026-04-01", "2027-03-31");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contractBody(tenantId, "2027-03-01", "2028-02-28")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_OVERLAP"));
  }

  @Test
  void create_endBeforeStart_returns400() throws Exception {
    roomIs("AVAILABLE");
    String tenantId = createTenant("012345678901");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contractBody(tenantId, "2026-04-01", "2026-03-01")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_INVALID_PERIOD"));
  }

  @Test
  void create_unknownTenant_returns404() throws Exception {
    roomIs("AVAILABLE");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(contractBody(UUID.randomUUID().toString(), "2026-04-01", "2027-03-31")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("TENANT_NOT_FOUND"));
  }

  @Test
  void create_missingFields_returns400() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/contracts"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
  }

  @Test
  void update_draftContract_changesGivenFields() throws Exception {
    roomIs("AVAILABLE");
    String contractId = createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/contracts/" + contractId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"monthlyRent\":2000000,\"terms\":\"Khong hut thuoc\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.monthlyRent").value(2000000))
        .andExpect(jsonPath("$.data.terms").value("Khong hut thuoc"))
        .andExpect(jsonPath("$.data.depositAmount").value(1800000));
  }

  @Test
  void update_nonDraftContract_returns409() throws Exception {
    roomIs("AVAILABLE");
    String contractId = createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");
    jdbcTemplate.update("UPDATE contracts SET status = 'ACTIVE' WHERE id = ?::uuid", contractId);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/contracts/" + contractId))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"monthlyRent\":2000000}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_NOT_EDITABLE"));
  }

  @Test
  void list_filtersByStatusAndRoom() throws Exception {
    roomIs("AVAILABLE");
    createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");

    mockMvc
        .perform(asAdmin(get("/api/v1/contracts?status=DRAFT&roomId=" + roomId)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalElements").value(1));
    mockMvc
        .perform(asAdmin(get("/api/v1/contracts?status=ACTIVE")))
        .andExpect(jsonPath("$.data.totalElements").value(0));
  }

  @Test
  void get_unknownId_returns404() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/contracts/" + UUID.randomUUID())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_NOT_FOUND"));
  }

  @Test
  void deleteTenant_withDraftContract_returns409() throws Exception {
    roomIs("AVAILABLE");
    String tenantId = createTenant("012345678901");
    createContract(tenantId, "2026-04-01", "2027-03-31");

    mockMvc
        .perform(
            asAdmin(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete(
                    "/api/v1/tenants/" + tenantId)))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("TENANT_HAS_OPEN_CONTRACT"));
  }

  @Test
  void activateThenTerminate_updatesContractStatus() throws Exception {
    roomIs("AVAILABLE");
    String contractId = createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");

    mockMvc
        .perform(asAdmin(post("/api/v1/contracts/" + contractId + "/activate")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("ACTIVE"));
    org.mockito.Mockito.verify(propertyGateway).changeRoomStatus(roomId, "AVAILABLE", "OCCUPIED");

    mockMvc
        .perform(asAdmin(post("/api/v1/contracts/" + contractId + "/terminate")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("TERMINATED"));
    org.mockito.Mockito.verify(propertyGateway).changeRoomStatus(roomId, "OCCUPIED", "AVAILABLE");
  }

  @Test
  void activate_twice_returns409() throws Exception {
    roomIs("AVAILABLE");
    String contractId = createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");
    mockMvc
        .perform(asAdmin(post("/api/v1/contracts/" + contractId + "/activate")))
        .andExpect(status().isOk());

    mockMvc
        .perform(asAdmin(post("/api/v1/contracts/" + contractId + "/activate")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_INVALID_STATE"));
  }

  @Test
  void terminate_draftContract_returns409() throws Exception {
    roomIs("AVAILABLE");
    String contractId = createContract(createTenant("012345678901"), "2026-04-01", "2027-03-31");

    mockMvc
        .perform(asAdmin(post("/api/v1/contracts/" + contractId + "/terminate")))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("CONTRACT_INVALID_STATE"));
  }
}
