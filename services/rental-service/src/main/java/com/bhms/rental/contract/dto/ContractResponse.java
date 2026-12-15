package com.bhms.rental.contract.dto;

import com.bhms.rental.contract.Contract;
import com.bhms.rental.contract.ContractStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractResponse(
    UUID id,
    String contractNo,
    UUID roomId,
    UUID propertyId,
    String roomCode,
    String propertyName,
    String propertyAddress,
    UUID primaryTenantId,
    String primaryTenantName,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal monthlyRent,
    BigDecimal depositAmount,
    int initialElectricIndex,
    int initialWaterIndex,
    ContractStatus status,
    String terms) {

  public static ContractResponse from(Contract c) {
    return new ContractResponse(
        c.getId(),
        c.getContractNo(),
        c.getRoomId(),
        c.getPropertyId(),
        c.getRoomCode(),
        c.getPropertyName(),
        c.getPropertyAddress(),
        c.getPrimaryTenant().getId(),
        c.getPrimaryTenant().getFullName(),
        c.getStartDate(),
        c.getEndDate(),
        c.getMonthlyRent(),
        c.getDepositAmount(),
        c.getInitialElectricIndex(),
        c.getInitialWaterIndex(),
        c.getStatus(),
        c.getTerms());
  }
}
