package com.bhms.rental.contract;

import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.contract.dto.RoomAvailabilityResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ContractService {

  private static final String ROOM_AVAILABLE = "AVAILABLE";

  private final PropertyGateway propertyGateway;

  /** Asks property-service whether a room can take a new contract. */
  public RoomAvailabilityResponse checkRoomAvailability(UUID roomId) {
    PropertyRoomView room = propertyGateway.getRoom(roomId);
    return new RoomAvailabilityResponse(
        room.id(),
        room.code(),
        room.propertyName(),
        room.status(),
        ROOM_AVAILABLE.equals(room.status()));
  }
}
