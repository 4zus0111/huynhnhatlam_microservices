package com.bhms.property.internal;

import com.bhms.property.internal.dto.InternalRoomResponse;
import com.bhms.property.internal.dto.InternalRoomStatusRequest;
import com.bhms.property.room.RoomService;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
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

  @GetMapping("/{id}")
  public InternalRoomResponse get(@PathVariable UUID id) {
    return roomService.getInternal(id);
  }

  @PatchMapping("/{id}/status")
  public InternalRoomResponse transitionStatus(
      @PathVariable UUID id, @Valid @RequestBody InternalRoomStatusRequest request) {
    return roomService.transitionStatus(id, request.from(), request.to());
  }
}
