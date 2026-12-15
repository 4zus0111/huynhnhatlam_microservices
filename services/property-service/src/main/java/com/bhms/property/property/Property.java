package com.bhms.property.property;

import com.bhms.common.web.audit.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

/** A boarding-house building. Soft-deleted; never exposed through the API directly. */
@Entity
@Table(name = "properties")
@SQLDelete(sql = "UPDATE properties SET deleted_at = now() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
@Getter
@Setter
public class Property extends SoftDeletableEntity {

  @Column(nullable = false, length = 20)
  private String code;

  @Column(nullable = false, length = 150)
  private String name;

  @Column(nullable = false)
  private String address;

  @Column(length = 100)
  private String ward;

  @Column(length = 100)
  private String district;

  @Column(length = 100)
  private String province;

  private String description;

  @Column(name = "electricity_unit_price", nullable = false, precision = 15, scale = 0)
  private BigDecimal electricityUnitPrice;

  @Column(name = "water_unit_price", nullable = false, precision = 15, scale = 0)
  private BigDecimal waterUnitPrice;

  @Column(name = "bank_id", length = 20)
  private String bankId;

  @Column(name = "bank_account_no", length = 30)
  private String bankAccountNo;

  @Column(name = "bank_account_name", length = 100)
  private String bankAccountName;
}
