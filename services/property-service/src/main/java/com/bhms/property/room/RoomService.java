package com.bhms.property.room;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.amenity.AmenityService;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.internal.dto.InternalRoomResponse;
import com.bhms.property.property.Property;
import com.bhms.property.property.PropertyService;
import com.bhms.property.room.dto.CreateRoomRequest;
import com.bhms.property.room.dto.RoomResponse;
import com.bhms.property.room.dto.UpdateRoomRequest;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomService {

  private final RoomRepository roomRepository;
  private final PropertyService propertyService;
  private final AmenityService amenityService;

  public PageResponse<RoomResponse> listByProperty(
      UUID propertyId,
      RoomStatus status,
      String q,
      BigDecimal minPrice,
      BigDecimal maxPrice,
      Integer floor,
      int page,
      int size) {
    propertyService.getEntity(propertyId);
    return PageResponses.from(
        roomRepository.findAll(
            RoomSpecifications.filter(propertyId, status, q, minPrice, maxPrice, floor),
            PageResponses.pageable(page, size, Sort.by("code"))),
        RoomResponse::from);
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
        property.getAddress(),
        room.getBasePrice(),
        room.getMaxOccupants(),
        room.getStatus());
  }

  @Transactional
  public RoomResponse create(UUID propertyId, CreateRoomRequest request) {
    Property property = propertyService.getEntity(propertyId);
    if (roomRepository.existsByPropertyIdAndCode(propertyId, request.code())) {
      throw new BusinessException(PropertyErrorCode.ROOM_CODE_DUPLICATED);
    }
    Room room = new Room();
    room.setProperty(property);
    room.setCode(request.code());
    room.setFloor(request.floor());
    room.setAreaM2(request.areaM2());
    room.setBasePrice(request.basePrice());
    room.setDepositDefault(request.depositDefault());
    room.setMaxOccupants(request.maxOccupants());
    room.setDescription(request.description());
    room.setStatus(RoomStatus.AVAILABLE);
    if (request.amenityIds() != null) {
      room.setAmenities(amenityService.getAllByIds(request.amenityIds()));
    }
    return RoomResponse.from(roomRepository.save(room));
  }

  @Transactional
  public RoomResponse update(UUID id, UpdateRoomRequest request) {
    Room room = getEntity(id);
    UUID propertyId = room.getProperty().getId();
    if (request.code() != null && !request.code().equals(room.getCode())) {
      if (roomRepository.existsByPropertyIdAndCodeAndIdNot(propertyId, request.code(), id)) {
        throw new BusinessException(PropertyErrorCode.ROOM_CODE_DUPLICATED);
      }
      room.setCode(request.code());
    }
    if (request.floor() != null) room.setFloor(request.floor());
    if (request.areaM2() != null) room.setAreaM2(request.areaM2());
    if (request.basePrice() != null) room.setBasePrice(request.basePrice());
    if (request.depositDefault() != null) room.setDepositDefault(request.depositDefault());
    if (request.maxOccupants() != null) room.setMaxOccupants(request.maxOccupants());
    if (request.description() != null) room.setDescription(request.description());
    if (request.amenityIds() != null) {
      room.setAmenities(amenityService.getAllByIds(request.amenityIds()));
    }
    return RoomResponse.from(room);
  }

  /**
   * Admin may only toggle AVAILABLE and MAINTENANCE. OCCUPIED is set by rental-service and cannot
   * be left or entered manually.
   */
  @Transactional
  public RoomResponse changeStatus(UUID id, RoomStatus target) {
    Room room = getEntity(id);
    if (room.getStatus() == RoomStatus.OCCUPIED || target == RoomStatus.OCCUPIED) {
      throw new BusinessException(PropertyErrorCode.ROOM_STATUS_LOCKED);
    }
    room.setStatus(target);
    return RoomResponse.from(room);
  }

  /**
   * Compare-and-set used by rental-service when a contract starts or ends: only AVAILABLE ->
   * OCCUPIED and OCCUPIED -> AVAILABLE are allowed, and the room must currently be in {@code from}.
   */
  @Transactional
  public InternalRoomResponse transitionStatus(UUID id, RoomStatus from, RoomStatus to) {
    Room room = getEntity(id);
    boolean allowed =
        (from == RoomStatus.AVAILABLE && to == RoomStatus.OCCUPIED)
            || (from == RoomStatus.OCCUPIED && to == RoomStatus.AVAILABLE);
    if (!allowed || room.getStatus() != from) {
      throw new BusinessException(PropertyErrorCode.ROOM_STATUS_CONFLICT);
    }
    room.setStatus(to);
    return getInternal(id);
  }

  @Transactional
  public void delete(UUID id) {
    Room room = getEntity(id);
    if (room.getStatus() == RoomStatus.OCCUPIED) {
      throw new BusinessException(PropertyErrorCode.ROOM_OCCUPIED);
    }
    roomRepository.delete(room);
  }

  public Room getEntity(UUID id) {
    return roomRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.ROOM_NOT_FOUND));
  }
}
