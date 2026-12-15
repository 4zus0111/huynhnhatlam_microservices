package com.bhms.property.property.dto;

import com.bhms.property.property.Property;
import java.math.BigDecimal;
import java.util.UUID;

public record PropertyResponse(
    UUID id,
    String code,
    String name,
    String address,
    String ward,
    String district,
    String province,
    String description,
    BigDecimal electricityUnitPrice,
    BigDecimal waterUnitPrice,
    String bankId,
    String bankAccountNo,
    String bankAccountName) {

  public static PropertyResponse from(Property p) {
    return new PropertyResponse(
        p.getId(),
        p.getCode(),
        p.getName(),
        p.getAddress(),
        p.getWard(),
        p.getDistrict(),
        p.getProvince(),
        p.getDescription(),
        p.getElectricityUnitPrice(),
        p.getWaterUnitPrice(),
        p.getBankId(),
        p.getBankAccountNo(),
        p.getBankAccountName());
  }
}
