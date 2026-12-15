package com.bhms.common.error;

/** Generic codes shared by all services. */
public enum CommonErrorCode implements ErrorCode {
  VALIDATION_ERROR(400, "Request validation failed."),
  UNAUTHENTICATED(401, "Authentication is required."),
  ACCESS_DENIED(403, "You do not have permission to perform this action."),
  RESOURCE_NOT_FOUND(404, "The requested resource was not found."),
  METHOD_NOT_ALLOWED(405, "HTTP method is not supported for this endpoint."),
  CONFLICT(409, "The request conflicts with the current state of the resource."),
  UNSUPPORTED_MEDIA_TYPE(415, "Content type is not supported."),
  INTERNAL_ERROR(500, "An unexpected error occurred."),
  DOWNSTREAM_ERROR(502, "A downstream service returned an unexpected error."),
  DOWNSTREAM_UNAVAILABLE(503, "A required downstream service is unavailable.");

  private final int httpStatus;
  private final String defaultMessage;

  CommonErrorCode(int httpStatus, String defaultMessage) {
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
