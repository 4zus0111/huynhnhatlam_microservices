package com.bhms.rental.tenant.dto;

import com.bhms.rental.tenant.Gender;
import com.bhms.rental.tenant.Tenant;
import java.time.LocalDate;
import java.util.UUID;

public record TenantResponse(
    UUID id,
    String fullName,
    String phone,
    String email,
    LocalDate dateOfBirth,
    Gender gender,
    String idNumber,
    LocalDate idIssueDate,
    String idIssuePlace,
    String permanentAddress,
    String occupation,
    String emergencyContactName,
    String emergencyContactPhone,
    String emergencyContactRelation,
    UUID userId) {

  public static TenantResponse from(Tenant t) {
    return new TenantResponse(
        t.getId(),
        t.getFullName(),
        t.getPhone(),
        t.getEmail(),
        t.getDateOfBirth(),
        t.getGender(),
        t.getIdNumber(),
        t.getIdIssueDate(),
        t.getIdIssuePlace(),
        t.getPermanentAddress(),
        t.getOccupation(),
        t.getEmergencyContactName(),
        t.getEmergencyContactPhone(),
        t.getEmergencyContactRelation(),
        t.getUserId());
  }
}
