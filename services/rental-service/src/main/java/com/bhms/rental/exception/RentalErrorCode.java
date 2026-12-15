package com.bhms.rental.exception;

import com.bhms.common.error.ErrorCode;

/** Error codes owned by rental-service. */
public enum RentalErrorCode implements ErrorCode {
  ROOM_NOT_FOUND(404, "Room was not found."),
  TENANT_NOT_FOUND(404, "Tenant was not found."),
  TENANT_ID_NUMBER_DUPLICATED(409, "A tenant with this ID number already exists."),
  TENANT_HAS_OPEN_CONTRACT(409, "Tenant has a draft or active contract and cannot be deleted."),
  CONTRACT_NOT_FOUND(404, "Contract was not found."),
  CONTRACT_NOT_EDITABLE(409, "Only DRAFT contracts can be edited."),
  CONTRACT_OVERLAP(409, "The room already has a contract in this period."),
  CONTRACT_INVALID_PERIOD(400, "Contract end date must be after the start date."),
  CONTRACT_INVALID_STATE(409, "Contract is not in the status required for this action."),
  ROOM_NOT_AVAILABLE(409, "Room is not available for a new contract.");

  private final int httpStatus;
  private final String defaultMessage;

  RentalErrorCode(int httpStatus, String defaultMessage) {
    this.httpStatus = httpStatus;
    this.defaultMessage = defaultMessage;
  }

  @Override
  public String code() {
    return name();
  }

  @Override
  public int httpStatus() {
    return httpStatus;
  }

  @Override
  public String defaultMessage() {
    return defaultMessage;
  }
}
