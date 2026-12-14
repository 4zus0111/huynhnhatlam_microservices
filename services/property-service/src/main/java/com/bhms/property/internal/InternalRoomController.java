package com.bhms.property.internal;

import com.bhms.property.internal.dto.InternalRoomResponse;
import com.bhms.property.property.Property;
import com.bhms.property.property.PropertyService;
import com.bhms.property.room.Room;
import com.bhms.property.room.RoomService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Service-to-service API. Not routed by the gateway; guarded by {@code X-Internal-Api-Key}
 * (ROLE_INTERNAL) in common-web.
 */
@RestController
@RequestMapping("/internal/rooms")
@RequiredArgsConstructor
public class InternalRoomController {

  private final RoomService roomService;
  private final PropertyService propertyService;

  @GetMapping("/{id}")
  public InternalRoomResponse get(@PathVariable UUID id) {
    Room room = roomService.getEntity(id);
    Property property = propertyService.getEntity(room.propertyId());
    return new InternalRoomResponse(
        room.id(),
        room.code(),
        property.id(),
        property.code(),
        property.name(),
        room.basePrice(),
        room.maxOccupants(),
        room.status());
  }
}
