package com.bhms.rental.contract;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.IntegrationTest;
import com.bhms.rental.client.dto.PropertyRoomView;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContractControllerTest extends IntegrationTest {

  @Test
  void roomAvailability_availableRoom_returnsEnvelopeWithData() throws Exception {
    UUID id = UUID.randomUUID();
    when(propertyGateway.getRoom(id))
        .thenReturn(
            new PropertyRoomView(
                id, "P101", UUID.randomUUID(), "NT01", "Nha tro Hoa Mai", "12 Nguyen Van Cu", BigDecimal.TEN, 2, "AVAILABLE"));

    mockMvc
        .perform(asAdmin(get("/api/v1/contracts/rooms/" + id + "/availability")))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.available").value(true))
        .andExpect(jsonPath("$.data.roomCode").value("P101"));
  }

  @Test
  void roomAvailability_downstreamDown_returns503() throws Exception {
    UUID id = UUID.randomUUID();
    when(propertyGateway.getRoom(id))
        .thenThrow(new BusinessException(CommonErrorCode.DOWNSTREAM_UNAVAILABLE));

    mockMvc
        .perform(asAdmin(get("/api/v1/contracts/rooms/" + id + "/availability")))
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.error.code").value("DOWNSTREAM_UNAVAILABLE"));
  }

  @Test
  void roomAvailability_asTenant_returns403() throws Exception {
    mockMvc
        .perform(asTenant(get("/api/v1/contracts/rooms/" + UUID.randomUUID() + "/availability")))
        .andExpect(status().isForbidden());
  }
}
