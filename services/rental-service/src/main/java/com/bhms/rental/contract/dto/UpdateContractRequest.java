package com.bhms.rental.contract.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** PATCH semantics for DRAFT contracts: null = unchanged. The room cannot be changed. */
public record UpdateContractRequest(
    UUID primaryTenantId,
    LocalDate startDate,
    LocalDate endDate,
    @DecimalMin("0") BigDecimal monthlyRent,
    @DecimalMin("0") BigDecimal depositAmount,
    @Min(0) Integer initialElectricIndex,
    @Min(0) Integer initialWaterIndex,
    String terms) {}
