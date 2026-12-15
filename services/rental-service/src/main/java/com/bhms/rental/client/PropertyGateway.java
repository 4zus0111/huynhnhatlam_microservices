package com.bhms.rental.client;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.exception.RentalErrorCode;
import feign.FeignException;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/** Wraps {@link PropertyClient} and maps downstream failures to business errors. */
@Slf4j
@Component
@RequiredArgsConstructor
public class PropertyGateway {

  private final PropertyClient client;

  public PropertyRoomView getRoom(UUID roomId) {
    try {
      return client.getRoom(roomId);
    } catch (FeignException.NotFound ex) {
      throw new BusinessException(RentalErrorCode.ROOM_NOT_FOUND);
    } catch (FeignException ex) {
      log.warn("property-service call failed: status={}", ex.status());
      throw new BusinessException(CommonErrorCode.DOWNSTREAM_UNAVAILABLE);
    }
  }
}
