package com.bhms.property.property.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreatePropertyRequest(
    @NotBlank @Size(max = 20) @Pattern(regexp = "^[A-Za-z0-9-]*$", message = "must contain only letters, digits and '-'")
        String code,
    @NotBlank @Size(max = 150) String name,
    @NotBlank @Size(max = 255) String address,
    @Size(max = 100) String ward,
    @Size(max = 100) String district,
    @Size(max = 100) String province,
    String description,
    @NotNull @DecimalMin("0") BigDecimal electricityUnitPrice,
    @NotNull @DecimalMin("0") BigDecimal waterUnitPrice,
    @Size(max = 20) String bankId,
    @Size(max = 30) String bankAccountNo,
    @Size(max = 100) String bankAccountName) {}
