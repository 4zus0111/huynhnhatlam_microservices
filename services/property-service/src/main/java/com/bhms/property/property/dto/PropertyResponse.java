package com.bhms.property.property.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PropertyResponse(
    UUID id,
    String code,
    String name,
    String address,
    BigDecimal electricityUnitPrice,
    BigDecimal waterUnitPrice) {}
