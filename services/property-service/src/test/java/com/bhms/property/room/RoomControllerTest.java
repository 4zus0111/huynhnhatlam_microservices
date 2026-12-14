package com.bhms.property.room;

import static com.bhms.property.property.PropertyControllerTest.asAdmin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.property.property.PropertyRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class RoomControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void listByProperty_existingProperty_returnsItsRooms() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/properties/" + PropertyRepository.NT01_ID + "/rooms")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalElements").value(3));
  }

  @Test
  void listByProperty_statusFilter_returnsOnlyMatchingRooms() throws Exception {
    mockMvc
        .perform(
            asAdmin(
                get("/api/v1/properties/" + PropertyRepository.NT01_ID + "/rooms?status=AVAILABLE")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalElements").value(1))
        .andExpect(jsonPath("$.data.content[0].code").value("P101"));
  }

  @Test
  void listByProperty_invalidStatus_returns400() throws Exception {
    mockMvc
        .perform(
            asAdmin(get("/api/v1/properties/" + PropertyRepository.NT01_ID + "/rooms?status=BOGUS")))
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
    mockMvc
        .perform(asAdmin(get("/api/v1/rooms/" + RoomRepository.NT01_P102_ID)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("OCCUPIED"));
  }

  @Test
  void get_unknownRoom_returns404() throws Exception {
    mockMvc
        .perform(asAdmin(get("/api/v1/rooms/" + UUID.randomUUID())))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("ROOM_NOT_FOUND"));
  }
}
