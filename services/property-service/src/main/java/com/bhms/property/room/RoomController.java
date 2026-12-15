package com.bhms.property.room;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.property.room.dto.CreateRoomRequest;
import com.bhms.property.room.dto.RoomResponse;
import com.bhms.property.room.dto.UpdateRoomRequest;
import com.bhms.property.room.dto.UpdateRoomStatusRequest;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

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
      @RequestParam(required = false) String q,
      @RequestParam(required = false) BigDecimal minPrice,
      @RequestParam(required = false) BigDecimal maxPrice,
      @RequestParam(required = false) Integer floor,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(
        roomService.listByProperty(propertyId, status, q, minPrice, maxPrice, floor, page, size));
  }

  @PostMapping("/properties/{propertyId}/rooms")
  public ResponseEntity<ApiResponse<RoomResponse>> create(
      @PathVariable UUID propertyId, @Valid @RequestBody CreateRoomRequest request) {
    RoomResponse created = roomService.create(propertyId, request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentContextPath()
            .path("/api/v1/rooms/{id}")
            .buildAndExpand(created.id())
            .toUri();
    return ResponseEntity.created(location).body(ApiResponses.ok(created));
  }

  @GetMapping("/rooms/{id}")
  public ApiResponse<RoomResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(roomService.get(id));
  }

  @PatchMapping("/rooms/{id}")
  public ApiResponse<RoomResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateRoomRequest request) {
    return ApiResponses.ok(roomService.update(id, request));
  }

  @PatchMapping("/rooms/{id}/status")
  public ApiResponse<RoomResponse> changeStatus(
      @PathVariable UUID id, @Valid @RequestBody UpdateRoomStatusRequest request) {
    return ApiResponses.ok(roomService.changeStatus(id, request.status()));
  }

  @DeleteMapping("/rooms/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    roomService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
