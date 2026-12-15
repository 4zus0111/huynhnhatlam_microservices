package com.bhms.rental.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.exception.RentalErrorCode;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PropertyGatewayTest {

  private final PropertyClient client = mock(PropertyClient.class);
  private final PropertyGateway gateway = new PropertyGateway(client);

  @Test
  void getRoom_downstream404_mapsToRoomNotFound() {
    UUID id = UUID.randomUUID();
    when(client.getRoom(id)).thenThrow(feignError(404));

    assertThatThrownBy(() -> gateway.getRoom(id))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> org.assertj.core.api.Assertions.assertThat(e.errorCode())
                .isEqualTo(RentalErrorCode.ROOM_NOT_FOUND));
  }

  @Test
  void getRoom_downstream500_mapsToDownstreamError502() {
    UUID id = UUID.randomUUID();
    when(client.getRoom(id)).thenThrow(feignError(500));

    assertThatThrownBy(() -> gateway.getRoom(id))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> org.assertj.core.api.Assertions.assertThat(e.errorCode())
                .isEqualTo(CommonErrorCode.DOWNSTREAM_ERROR));
  }

  @Test
  void getRoom_downstream503_mapsToDownstreamUnavailable() {
    UUID id = UUID.randomUUID();
    when(client.getRoom(id)).thenThrow(feignError(503));

    assertThatThrownBy(() -> gateway.getRoom(id))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> org.assertj.core.api.Assertions.assertThat(e.errorCode())
                .isEqualTo(CommonErrorCode.DOWNSTREAM_UNAVAILABLE));
  }

  @Test
  void getRoom_connectionRefused_mapsToDownstreamUnavailable() {
    UUID id = UUID.randomUUID();
    Request request =
        Request.create(
            Request.HttpMethod.GET,
            "http://localhost:8082/internal/rooms/x",
            Collections.emptyMap(),
            null,
            StandardCharsets.UTF_8,
            new RequestTemplate());
    when(client.getRoom(id))
        .thenThrow(
            new feign.RetryableException(
                -1, "Connection refused", Request.HttpMethod.GET, (Long) null, request));

    assertThatThrownBy(() -> gateway.getRoom(id))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> org.assertj.core.api.Assertions.assertThat(e.errorCode())
                .isEqualTo(CommonErrorCode.DOWNSTREAM_UNAVAILABLE));
  }

  private static FeignException feignError(int status) {
    Request request =
        Request.create(
            Request.HttpMethod.GET,
            "http://localhost:8082/internal/rooms/x",
            Collections.emptyMap(),
            null,
            StandardCharsets.UTF_8,
            new RequestTemplate());
    return FeignException.errorStatus(
        "getRoom",
        feign.Response.builder()
            .status(status)
            .reason("x")
            .request(request)
            .headers(Collections.emptyMap())
            .build());
  }
}
