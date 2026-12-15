package com.bhms.property.internal.dto;

import com.bhms.property.room.RoomStatus;
import java.math.BigDecimal;
import java.util.UUID;

/** Room snapshot for service-to-service callers (plain JSON, no envelope). */
public record InternalRoomResponse(
    UUID id,
    String code,
    UUID propertyId,
    String propertyCode,
    String propertyName,
    String propertyAddress,
    BigDecimal basePrice,
    int maxOccupants,
    RoomStatus status) {}
