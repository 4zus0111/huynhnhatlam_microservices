package com.bhms.rental.contract;

import com.bhms.common.web.audit.BaseEntity;
import com.bhms.rental.tenant.Tenant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/**
 * Rental contract. Never deleted (legal record): it ends as EXPIRED or TERMINATED. Room and
 * property are referenced by id only; display data is a snapshot taken at creation.
 */
@Entity
@Table(name = "contracts")
@Getter
@Setter
public class Contract extends BaseEntity {

  @Column(name = "contract_no", nullable = false, unique = true, length = 30)
  private String contractNo;

  @Column(name = "room_id", nullable = false, updatable = false)
  private UUID roomId;

  @Column(name = "property_id", nullable = false, updatable = false)
  private UUID propertyId;

  @Column(name = "room_code", nullable = false, length = 20)
  private String roomCode;

  @Column(name = "property_name", nullable = false, length = 150)
  private String propertyName;

  @Column(name = "property_address")
  private String propertyAddress;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "primary_tenant_id", nullable = false)
  private Tenant primaryTenant;

  @Column(name = "start_date", nullable = false)
  private LocalDate startDate;

  @Column(name = "end_date", nullable = false)
  private LocalDate endDate;

  @Column(name = "monthly_rent", nullable = false, precision = 15, scale = 0)
  private BigDecimal monthlyRent;

  @Column(name = "deposit_amount", nullable = false, precision = 15, scale = 0)
  private BigDecimal depositAmount;

  @Column(name = "initial_electric_index", nullable = false)
  private int initialElectricIndex;

  @Column(name = "initial_water_index", nullable = false)
  private int initialWaterIndex;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ContractStatus status = ContractStatus.DRAFT;

  private String terms;

  @Version private long version;
}
