package com.bhms.rental.client.dto;

import java.math.BigDecimal;
import java.util.UUID;

/** Room snapshot as returned by property-service {@code GET /internal/rooms/{id}}. */
public record PropertyRoomView(
    UUID id,
    String code,
    UUID propertyId,
    String propertyCode,
    String propertyName,
    String propertyAddress,
    BigDecimal basePrice,
    int maxOccupants,
    String status) {}
