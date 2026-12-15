package com.bhms.billing.invoice.dto;

import com.bhms.billing.invoice.Invoice;
import com.bhms.billing.invoice.InvoiceStatus;
import com.bhms.billing.invoice.InvoiceType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record InvoiceResponse(
    UUID id,
    String invoiceNo,
    UUID contractId,
    String contractNo,
    UUID tenantId,
    String tenantName,
    String roomCode,
    String propertyName,
    InvoiceType type,
    BigDecimal amount,
    LocalDate dueDate,
    InvoiceStatus status) {

  public static InvoiceResponse from(Invoice i) {
    return new InvoiceResponse(
        i.getId(),
        i.getInvoiceNo(),
        i.getContractId(),
        i.getContractNo(),
        i.getTenantId(),
        i.getTenantName(),
        i.getRoomCode(),
        i.getPropertyName(),
        i.getType(),
        i.getAmount(),
        i.getDueDate(),
        i.getStatus());
  }
}
