package com.bhms.rental.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.exception.RentalErrorCode;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContractServiceTest {

  private final PropertyGateway gateway = mock(PropertyGateway.class);
  private final ContractService service = new ContractService(gateway);

  @Test
  void checkRoomAvailability_availableRoom_returnsAvailableTrue() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenReturn(view(id, "AVAILABLE"));

    var result = service.checkRoomAvailability(id);

    assertThat(result.available()).isTrue();
    assertThat(result.roomCode()).isEqualTo("P101");
    assertThat(result.propertyName()).isEqualTo("Nha tro Hoa Mai");
  }

  @Test
  void checkRoomAvailability_occupiedRoom_returnsAvailableFalse() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenReturn(view(id, "OCCUPIED"));

    assertThat(service.checkRoomAvailability(id).available()).isFalse();
  }

  @Test
  void checkRoomAvailability_roomNotFound_propagatesBusinessException() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenThrow(new BusinessException(RentalErrorCode.ROOM_NOT_FOUND));

    assertThatThrownBy(() -> service.checkRoomAvailability(id))
        .isInstanceOf(BusinessException.class)
        .extracting(e -> ((BusinessException) e).errorCode())
        .isEqualTo(RentalErrorCode.ROOM_NOT_FOUND);
  }

  private static PropertyRoomView view(UUID id, String status) {
    return new PropertyRoomView(
        id,
        "P101",
        UUID.randomUUID(),
        "NT01",
        "Nha tro Hoa Mai",
        new BigDecimal("1800000"),
        2,
        status);
  }
}
