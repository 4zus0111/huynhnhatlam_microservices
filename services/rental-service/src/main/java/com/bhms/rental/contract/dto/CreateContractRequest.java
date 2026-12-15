package com.bhms.rental.contract.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CreateContractRequest(
    @NotNull UUID roomId,
    @NotNull UUID primaryTenantId,
    @NotNull LocalDate startDate,
    @NotNull LocalDate endDate,
    @NotNull @DecimalMin("0") BigDecimal monthlyRent,
    @NotNull @DecimalMin("0") BigDecimal depositAmount,
    @NotNull @Min(0) Integer initialElectricIndex,
    @NotNull @Min(0) Integer initialWaterIndex,
    String terms) {}
