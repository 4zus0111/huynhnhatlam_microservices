package com.bhms.property.exception;

import com.bhms.common.error.ErrorCode;

/** Error codes owned by property-service. */
public enum PropertyErrorCode implements ErrorCode {
  PROPERTY_NOT_FOUND(404, "Property was not found."),
  ROOM_NOT_FOUND(404, "Room was not found.");

  private final int httpStatus;
  private final String defaultMessage;

  PropertyErrorCode(int httpStatus, String defaultMessage) {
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
