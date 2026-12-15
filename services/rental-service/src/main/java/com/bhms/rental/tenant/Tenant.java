package com.bhms.rental.tenant;

import com.bhms.common.web.audit.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/** A renter's profile. Contains personal data: never log its fields. */
@Entity
@Table(name = "tenants")
@SQLDelete(sql = "UPDATE tenants SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
public class Tenant extends SoftDeletableEntity {

  @Column(name = "full_name", nullable = false, length = 150)
  private String fullName;

  @Column(nullable = false, length = 20)
  private String phone;

  @Column(length = 150)
  private String email;

  @Column(name = "date_of_birth")
  private LocalDate dateOfBirth;

  @Enumerated(EnumType.STRING)
  @Column(length = 10)
  private Gender gender;

  @Column(name = "id_number", nullable = false, length = 20)
  private String idNumber;

  @Column(name = "id_issue_date")
  private LocalDate idIssueDate;

  @Column(name = "id_issue_place", length = 150)
  private String idIssuePlace;

  @Column(name = "permanent_address")
  private String permanentAddress;

  @Column(length = 100)
  private String occupation;

  @Column(name = "emergency_contact_name", length = 150)
  private String emergencyContactName;

  @Column(name = "emergency_contact_phone", length = 20)
  private String emergencyContactPhone;

  @Column(name = "emergency_contact_relation", length = 50)
  private String emergencyContactRelation;

  @Column(name = "user_id")
  private UUID userId;
}
