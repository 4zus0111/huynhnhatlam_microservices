package com.bhms.property.room.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

/** PATCH semantics: a null field means "leave unchanged". Status has its own endpoint. */
public record UpdateRoomRequest(
    @Size(min = 1, max = 20) String code,
    Integer floor,
    @DecimalMin("0") @Digits(integer = 4, fraction = 2) BigDecimal areaM2,
    @DecimalMin("0") BigDecimal basePrice,
    @DecimalMin("0") BigDecimal depositDefault,
    @Min(1) Integer maxOccupants,
    String description,
    Set<UUID> amenityIds) {}
