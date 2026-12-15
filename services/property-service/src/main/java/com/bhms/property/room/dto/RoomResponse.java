package com.bhms.property.room.dto;

import com.bhms.property.amenity.Amenity;
import com.bhms.property.amenity.dto.AmenityResponse;
import com.bhms.property.room.Room;
import com.bhms.property.room.RoomStatus;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public record RoomResponse(
    UUID id,
    UUID propertyId,
    String code,
    Integer floor,
    BigDecimal areaM2,
    BigDecimal basePrice,
    BigDecimal depositDefault,
    int maxOccupants,
    RoomStatus status,
    String description,
    List<AmenityResponse> amenities) {

  public static RoomResponse from(Room r) {
    return new RoomResponse(
        r.getId(),
        r.getProperty().getId(),
        r.getCode(),
        r.getFloor(),
        r.getAreaM2(),
        r.getBasePrice(),
        r.getDepositDefault(),
        r.getMaxOccupants(),
        r.getStatus(),
        r.getDescription(),
        r.getAmenities().stream()
            .sorted(Comparator.comparing(Amenity::getName))
            .map(AmenityResponse::from)
            .toList());
  }
}
