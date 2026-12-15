package com.bhms.property.room;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.property.IntegrationTest;
import com.bhms.property.property.Property;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

class RoomCrudApiTest extends IntegrationTest {

  private static final String VALID_BODY =
      "{\"code\":\"P301\",\"floor\":3,\"areaM2\":24.5,\"basePrice\":2100000,\"maxOccupants\":3}";

  @Test
  void create_validBody_returns201AvailableRoom() throws Exception {
    Property property = saveProperty("NT01");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + property.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.status").value("AVAILABLE"))
        .andExpect(jsonPath("$.data.areaM2").value(24.5))
        .andExpect(jsonPath("$.data.propertyId").value(property.getId().toString()));
  }

  @Test
  void create_duplicateCodeInSameProperty_returns409() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P301", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + property.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_CODE_DUPLICATED"));
  }

  @Test
  void create_sameCodeInOtherProperty_returns201() throws Exception {
    saveRoom(saveProperty("NT01"), "P301", RoomStatus.AVAILABLE);
    Property other = saveProperty("NT02");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + other.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isCreated());
  }

  @Test
  void create_invalidBody_returns400() throws Exception {
    Property property = saveProperty("NT01");

    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + property.getId() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"code\":\"P1\",\"basePrice\":-5,\"maxOccupants\":0}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
  }

  @Test
  void create_unknownProperty_returns404() throws Exception {
    mockMvc
        .perform(
            asAdmin(post("/api/v1/properties/" + UUID.randomUUID() + "/rooms"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(VALID_BODY))
        .andExpect(status().isNotFound());
  }

  @Test
  void update_partialBody_changesOnlyGivenFields() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/rooms/" + room.getId()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"basePrice\":2500000}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.basePrice").value(2500000))
        .andExpect(jsonPath("$.data.code").value("P101"))
        .andExpect(jsonPath("$.data.maxOccupants").value(2));
  }

  @Test
  void changeStatus_availableToMaintenance_returns200() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/rooms/" + room.getId() + "/status"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"MAINTENANCE\"}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("MAINTENANCE"));
  }

  @Test
  void changeStatus_fromOccupied_returns409() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.OCCUPIED);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/rooms/" + room.getId() + "/status"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"AVAILABLE\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_STATUS_LOCKED"));
  }

  @Test
  void changeStatus_toOccupiedManually_returns409() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            asAdmin(patch("/api/v1/rooms/" + room.getId() + "/status"))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"OCCUPIED\"}"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_STATUS_LOCKED"));
  }

  @Test
  void delete_availableRoom_returns204ThenNotFound() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc.perform(asAdmin(delete("/api/v1/rooms/" + room.getId()))).andExpect(status().isNoContent());
    mockMvc.perform(asAdmin(get("/api/v1/rooms/" + room.getId()))).andExpect(status().isNotFound());
  }

  @Test
  void delete_occupiedRoom_returns409() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.OCCUPIED);

    mockMvc
        .perform(asAdmin(delete("/api/v1/rooms/" + room.getId())))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_OCCUPIED"));
  }

  @Test
  void list_filtersByQueryPriceAndFloor() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P101", RoomStatus.AVAILABLE);
    Room expensive = saveRoom(property, "P201", RoomStatus.AVAILABLE);
    expensive.setFloor(2);
    expensive.setBasePrice(java.math.BigDecimal.valueOf(3000000));
    roomRepository.save(expensive);

    String base = "/api/v1/properties/" + property.getId() + "/rooms";
    mockMvc
        .perform(asAdmin(get(base + "?q=p2")))
        .andExpect(jsonPath("$.data.totalElements").value(1));
    mockMvc
        .perform(asAdmin(get(base + "?minPrice=2000000")))
        .andExpect(jsonPath("$.data.content[0].code").value("P201"));
    mockMvc
        .perform(asAdmin(get(base + "?floor=1")))
        .andExpect(jsonPath("$.data.content[0].code").value("P101"));
  }
}
