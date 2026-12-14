package com.bhms.property.property;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * A boarding-house building. Held in memory for now; replaced by a JPA entity in the persistence
 * step of the property phase.
 */
public record Property(
    UUID id,
    String code,
    String name,
    String address,
    BigDecimal electricityUnitPrice,
    BigDecimal waterUnitPrice) {}
