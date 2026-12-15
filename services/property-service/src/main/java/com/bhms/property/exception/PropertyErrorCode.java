package com.bhms.property.exception;

import com.bhms.common.error.ErrorCode;

/** Error codes owned by property-service. */
public enum PropertyErrorCode implements ErrorCode {
  PROPERTY_NOT_FOUND(404, "Property was not found."),
  ROOM_NOT_FOUND(404, "Room was not found."),
  PROPERTY_CODE_DUPLICATED(409, "A property with this code already exists."),
  PROPERTY_HAS_OCCUPIED_ROOMS(409, "Property has occupied rooms and cannot be deleted."),
  ROOM_CODE_DUPLICATED(409, "A room with this code already exists in the property."),
  ROOM_STATUS_LOCKED(
      409, "Room status is controlled by contracts; only AVAILABLE and MAINTENANCE can be toggled."),
  ROOM_OCCUPIED(409, "Room is occupied and cannot be deleted."),
  ROOM_STATUS_CONFLICT(409, "Room is not in the expected status for this change."),
  AMENITY_NOT_FOUND(404, "Amenity was not found."),
  AMENITY_NAME_DUPLICATED(409, "An amenity with this name already exists."),
  AMENITY_IN_USE(409, "Amenity is used by rooms and cannot be deleted.");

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
