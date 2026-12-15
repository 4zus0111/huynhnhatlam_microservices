package com.bhms.billing.invoice;

import com.bhms.common.web.audit.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

/** Invoice snapshot; contract, tenant and room are referenced by id plus display copies. */
@Entity
@Table(name = "invoices")
@Getter
@Setter
public class Invoice extends BaseEntity {

  @Column(name = "invoice_no", nullable = false, unique = true, length = 40)
  private String invoiceNo;

  @Column(name = "contract_id", nullable = false, updatable = false)
  private UUID contractId;

  @Column(name = "contract_no", nullable = false, length = 30)
  private String contractNo;

  @Column(name = "tenant_id", nullable = false)
  private UUID tenantId;

  @Column(name = "tenant_name", nullable = false, length = 150)
  private String tenantName;

  @Column(name = "room_code", nullable = false, length = 20)
  private String roomCode;

  @Column(name = "property_name", nullable = false, length = 150)
  private String propertyName;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private InvoiceType type;

  @Column(nullable = false, precision = 15, scale = 0)
  private BigDecimal amount;

  @Column(name = "due_date", nullable = false)
  private LocalDate dueDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private InvoiceStatus status;
}
