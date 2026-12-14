package com.bhms.property.room;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.property.room.dto.RoomResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class RoomController {

  private final RoomService roomService;

  @GetMapping("/properties/{propertyId}/rooms")
  public ApiResponse<PageResponse<RoomResponse>> listByProperty(
      @PathVariable UUID propertyId,
      @RequestParam(required = false) RoomStatus status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(roomService.listByProperty(propertyId, status, page, size));
  }

  @GetMapping("/rooms/{id}")
  public ApiResponse<RoomResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(roomService.get(id));
  }
}
