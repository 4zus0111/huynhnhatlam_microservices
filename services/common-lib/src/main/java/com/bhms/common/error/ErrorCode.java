package com.bhms.common.error;

/** Implemented by each service's error-code enum. Codes are {@code DOMAIN_REASON} in UPPER_SNAKE_CASE. */
public interface ErrorCode {

  String code();

  int httpStatus();

  /** English message; the frontend maps {@link #code()} to Vietnamese text. */
  String defaultMessage();
}
