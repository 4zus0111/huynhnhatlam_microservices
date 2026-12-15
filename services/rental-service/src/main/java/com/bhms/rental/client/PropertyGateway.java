package com.bhms.rental.client;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.client.dto.RoomStatusChange;
import com.bhms.rental.exception.RentalErrorCode;
import feign.FeignException;
import feign.RetryableException;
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
      throw downstreamFailure(ex);
    }
  }

  /**
   * Compare-and-set of the room status in property-service. A 409 means the room is not in the
   * expected status (for example already occupied).
   */
  public void changeRoomStatus(UUID roomId, String from, String to) {
    try {
      client.changeRoomStatus(roomId, new RoomStatusChange(from, to));
    } catch (FeignException.NotFound ex) {
      throw new BusinessException(RentalErrorCode.ROOM_NOT_FOUND);
    } catch (FeignException.Conflict ex) {
      throw new BusinessException(RentalErrorCode.ROOM_NOT_AVAILABLE);
    } catch (FeignException ex) {
      throw downstreamFailure(ex);
    }
  }

  /**
   * Connection failures, timeouts and a 503 mean "unavailable" (503); any other unexpected answer
   * means the dependency misbehaved (502).
   */
  private BusinessException downstreamFailure(FeignException ex) {
    log.warn("property-service call failed: status={}", ex.status());
    boolean unavailable = ex instanceof RetryableException || ex.status() == 503;
    return new BusinessException(
        unavailable ? CommonErrorCode.DOWNSTREAM_UNAVAILABLE : CommonErrorCode.DOWNSTREAM_ERROR);
  }
}
