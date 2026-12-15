package com.bhms.property.room;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.common.security.HeaderNames;
import com.bhms.property.IntegrationTest;
import com.bhms.property.property.Property;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RoomReadApiTest extends IntegrationTest {

  @Test
  void listByProperty_existingProperty_returnsItsRooms() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P101", RoomStatus.AVAILABLE);
    saveRoom(property, "P102", RoomStatus.OCCUPIED);
    saveRoom(saveProperty("NT02"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + property.getId() + "/rooms")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalElements").value(2));
  }

  @Test
  void listByProperty_statusFilter_returnsOnlyMatchingRooms() throws Exception {
    Property property = saveProperty("NT01");
    saveRoom(property, "P101", RoomStatus.AVAILABLE);
    saveRoom(property, "P102", RoomStatus.OCCUPIED);

    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + property.getId() + "/rooms?status=AVAILABLE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalElements").value(1))
        .andExpect(jsonPath("$.data.content[0].code").value("P101"));
  }

  @Test
  void listByProperty_invalidStatus_returns400() throws Exception {
    Property property = saveProperty("NT01");

    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + property.getId() + "/rooms?status=BOGUS")))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"));
  }

  @Test
  void listByProperty_unknownProperty_returns404() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + UUID.randomUUID() + "/rooms")))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("PROPERTY_NOT_FOUND"));
  }

  @Test
  void get_existingRoom_returnsRoom() throws Exception {
    Property property = saveProperty("NT01");
    Room room = saveRoom(property, "P102", RoomStatus.OCCUPIED);

    mockMvc
        .perform(asAdmin(get("/api/v1/rooms/" + room.getId())))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("OCCUPIED"))
        .andExpect(jsonPath("$.data.propertyId").value(property.getId().toString()));
  }

  @Test
  void get_unknownRoom_returns404() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/rooms/" + UUID.randomUUID())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("ROOM_NOT_FOUND"));
  }

  @Test
  void internalGet_validKey_returnsRoomWithPropertySnapshot() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    mockMvc
        .perform(
            get("/internal/rooms/" + room.getId()).header(HeaderNames.INTERNAL_API_KEY, "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("P101"))
        .andExpect(jsonPath("$.propertyName").value("Nha tro NT01"))
        .andExpect(jsonPath("$.propertyAddress").value("12 Nguyen Van Cu, Can Tho"))
        .andExpect(jsonPath("$.status").value("AVAILABLE"));
  }

  @Test
  void internalGet_wrongKey_returns401() throws Exception {
    mockMvc
        .perform(
            get("/internal/rooms/" + UUID.randomUUID()).header(HeaderNames.INTERNAL_API_KEY, "no"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void internalGet_unknownRoom_returns404() throws Exception {
    mockMvc
        .perform(
            get("/internal/rooms/" + UUID.randomUUID())
                .header(HeaderNames.INTERNAL_API_KEY, "test-key"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("ROOM_NOT_FOUND"));
  }

  private org.springframework.test.web.servlet.ResultActions transition(
      UUID roomId, String from, String to) throws Exception {
    return mockMvc.perform(
        patch("/internal/rooms/" + roomId + "/status")
            .header(HeaderNames.INTERNAL_API_KEY, "test-key")
            .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
            .content("{\"from\":\"" + from + "\",\"to\":\"" + to + "\"}"));
  }

  @Test
  void internalTransition_availableToOccupied_updatesRoom() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    transition(room.getId(), "AVAILABLE", "OCCUPIED")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.status").value("OCCUPIED"));
    mockMvc
        .perform(asAdmin(get("/api/v1/rooms/" + room.getId())))
        .andExpect(jsonPath("$.data.status").value("OCCUPIED"));
  }

  @Test
  void internalTransition_roomNotInExpectedStatus_returns409() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.MAINTENANCE);

    transition(room.getId(), "AVAILABLE", "OCCUPIED")
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_STATUS_CONFLICT"));
  }

  @Test
  void internalTransition_unsupportedPair_returns409() throws Exception {
    Room room = saveRoom(saveProperty("NT01"), "P101", RoomStatus.AVAILABLE);

    transition(room.getId(), "AVAILABLE", "MAINTENANCE")
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.error.code").value("ROOM_STATUS_CONFLICT"));
  }
}
