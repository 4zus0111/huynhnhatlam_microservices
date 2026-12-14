package com.bhms.property.room;

import java.math.BigDecimal;
import java.util.UUID;

/** A rentable room. Held in memory for now; replaced by a JPA entity in the persistence step. */
public record Room(
    UUID id,
    UUID propertyId,
    String code,
    int floor,
    BigDecimal areaM2,
    BigDecimal basePrice,
    int maxOccupants,
    RoomStatus status) {}
