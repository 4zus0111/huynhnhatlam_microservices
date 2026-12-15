package com.bhms.common.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Payload of {@code contract.activated} and {@code contract.terminated} (fat event: consumers need
 * no callback to rental-service). {@code tenantEmail} may be null.
 */
public record ContractEventPayload(
    UUID contractId,
    String contractNo,
    UUID roomId,
    String roomCode,
    UUID propertyId,
    String propertyName,
    UUID tenantId,
    String tenantName,
    String tenantEmail,
    LocalDate startDate,
    LocalDate endDate,
    BigDecimal monthlyRent,
    BigDecimal depositAmount) {}
