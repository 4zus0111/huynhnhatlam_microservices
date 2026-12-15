package com.bhms.rental.exception;

import com.bhms.common.error.ErrorCode;

/** Error codes owned by rental-service. */
public enum RentalErrorCode implements ErrorCode {
  ROOM_NOT_FOUND(404, "Room was not found.");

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
