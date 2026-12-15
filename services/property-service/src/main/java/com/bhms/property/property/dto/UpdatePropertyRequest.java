package com.bhms.property.property.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** PATCH semantics: a null field means "leave unchanged". */
public record UpdatePropertyRequest(
    @Size(min = 1, max = 20) @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "must contain only letters, digits and '-'")
        String code,
    @Size(min = 1, max = 150) String name,
    @Size(min = 1, max = 255) String address,
    @Size(max = 100) String ward,
    @Size(max = 100) String district,
    @Size(max = 100) String province,
    String description,
    @DecimalMin("0") BigDecimal electricityUnitPrice,
    @DecimalMin("0") BigDecimal waterUnitPrice,
    @Size(max = 20) String bankId,
    @Size(max = 30) String bankAccountNo,
    @Size(max = 100) String bankAccountName) {}
