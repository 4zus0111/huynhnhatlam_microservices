package com.bhms.rental.contract;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.security.HeaderNames;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.client.dto.PropertyRoomView;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class ContractControllerTest {

  @Autowired private MockMvc mockMvc;
  @MockitoBean private PropertyGateway propertyGateway;

  @Test
  void roomAvailability_availableRoom_returnsEnvelopeWithData() throws Exception {
    UUID id = UUID.randomUUID();
    when(propertyGateway.getRoom(id))
        .thenReturn(
            new PropertyRoomView(
                id, "P101", UUID.randomUUID(), "NT01", "Nha tro Hoa Mai", BigDecimal.TEN, 2, "AVAILABLE"));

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
        .perform(
            get("/api/v1/contracts/rooms/" + UUID.randomUUID() + "/availability")
                .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
                .header(HeaderNames.USER_ROLES, "TENANT"))
        .andExpect(status().isForbidden());
  }

  private static MockHttpServletRequestBuilder asAdmin(MockHttpServletRequestBuilder builder) {
    return builder
        .header(HeaderNames.USER_ID, UUID.randomUUID().toString())
        .header(HeaderNames.USER_ROLES, "ADMIN");
  }
}
