package com.bhms.property.room;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.paging.Pages;
import com.bhms.property.property.PropertyService;
import com.bhms.property.room.dto.RoomResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RoomService {

  private final RoomRepository roomRepository;
  private final PropertyService propertyService;

  public PageResponse<RoomResponse> listByProperty(
      UUID propertyId, RoomStatus status, int page, int size) {
    propertyService.getEntity(propertyId);
    List<RoomResponse> rooms =
        roomRepository.findByPropertyId(propertyId).stream()
            .filter(r -> status == null || r.status() == status)
            .map(RoomService::toResponse)
            .toList();
    return Pages.slice(rooms, page, size);
  }

  public RoomResponse get(UUID id) {
    return toResponse(getEntity(id));
  }

  public Room getEntity(UUID id) {
    return roomRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.ROOM_NOT_FOUND));
  }

  private static RoomResponse toResponse(Room r) {
    return new RoomResponse(
        r.id(),
        r.propertyId(),
        r.code(),
        r.floor(),
        r.areaM2(),
        r.basePrice(),
        r.maxOccupants(),
        r.status());
  }
}
