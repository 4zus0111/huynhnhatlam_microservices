package com.bhms.property.room.dto;

import com.bhms.property.room.RoomStatus;
import java.math.BigDecimal;
import java.util.UUID;

public record RoomResponse(
    UUID id,
    UUID propertyId,
    String code,
    int floor,
    BigDecimal areaM2,
    BigDecimal basePrice,
    int maxOccupants,
    RoomStatus status) {}
