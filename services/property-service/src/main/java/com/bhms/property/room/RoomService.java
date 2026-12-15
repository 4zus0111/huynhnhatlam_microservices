package com.bhms.property.room;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.internal.dto.InternalRoomResponse;
import com.bhms.property.property.Property;
import com.bhms.property.property.PropertyService;
import com.bhms.property.room.dto.RoomResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomService {

  private final RoomRepository roomRepository;
  private final PropertyService propertyService;

  public PageResponse<RoomResponse> listByProperty(
      UUID propertyId, RoomStatus status, int page, int size) {
    propertyService.getEntity(propertyId);
    Pageable pageable = PageResponses.pageable(page, size, Sort.by("code"));
    Page<Room> rooms =
        status == null
            ? roomRepository.findByPropertyId(propertyId, pageable)
            : roomRepository.findByPropertyIdAndStatus(propertyId, status, pageable);
    return PageResponses.from(rooms, RoomResponse::from);
  }

  public RoomResponse get(UUID id) {
    return RoomResponse.from(getEntity(id));
  }

  /** Room plus property snapshot for service-to-service callers. */
  public InternalRoomResponse getInternal(UUID id) {
    Room room = getEntity(id);
    Property property = room.getProperty();
    return new InternalRoomResponse(
        room.getId(),
        room.getCode(),
        property.getId(),
        property.getCode(),
        property.getName(),
        room.getBasePrice(),
        room.getMaxOccupants(),
        room.getStatus());
  }

  public Room getEntity(UUID id) {
    return roomRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.ROOM_NOT_FOUND));
  }
}
