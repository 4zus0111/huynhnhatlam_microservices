package com.bhms.rental.tenant.dto;

import com.bhms.rental.tenant.Gender;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record CreateTenantRequest(
    @NotBlank @Size(max = 150) String fullName,
    @NotBlank @Pattern(regexp = "^[0-9+ ]{8,20}$", message = "must be a valid phone number")
        String phone,
    @Email @Size(max = 150) String email,
    @Past LocalDate dateOfBirth,
    Gender gender,
    @NotBlank @Pattern(regexp = "^[0-9]{9,12}$", message = "must be 9 to 12 digits") String idNumber,
    @Past LocalDate idIssueDate,
    @Size(max = 150) String idIssuePlace,
    @Size(max = 255) String permanentAddress,
    @Size(max = 100) String occupation,
    @Size(max = 150) String emergencyContactName,
    @Pattern(regexp = "^[0-9+ ]{8,20}$", message = "must be a valid phone number")
        String emergencyContactPhone,
    @Size(max = 50) String emergencyContactRelation) {}
