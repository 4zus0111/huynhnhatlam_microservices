package com.bhms.property.internal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.common.security.HeaderNames;
import com.bhms.property.room.RoomRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "bhms.internal.api-key=test-key")
@AutoConfigureMockMvc
class InternalRoomControllerTest {

  @Autowired private MockMvc mockMvc;

  @Test
  void get_validKey_returnsRoomWithPropertySnapshot() throws Exception {
    mockMvc
        .perform(
            get("/internal/rooms/" + RoomRepository.NT01_P101_ID)
                .header(HeaderNames.INTERNAL_API_KEY, "test-key"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.code").value("P101"))
        .andExpect(jsonPath("$.propertyName").value("Nha tro Hoa Mai"))
        .andExpect(jsonPath("$.status").value("AVAILABLE"));
  }

  @Test
  void get_missingKey_returns401() throws Exception {
    mockMvc
        .perform(get("/internal/rooms/" + RoomRepository.NT01_P101_ID))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void get_wrongKey_returns401() throws Exception {
    mockMvc
        .perform(
            get("/internal/rooms/" + RoomRepository.NT01_P101_ID)
                .header(HeaderNames.INTERNAL_API_KEY, "nope"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void get_unknownRoom_returns404() throws Exception {
    mockMvc
        .perform(
            get("/internal/rooms/" + UUID.randomUUID())
                .header(HeaderNames.INTERNAL_API_KEY, "test-key"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error.code").value("ROOM_NOT_FOUND"));
  }
}
