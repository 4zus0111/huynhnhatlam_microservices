package com.bhms.common.api;

import java.util.List;

/** Error body inside {@link ApiResponse}. {@code details} is never null. */
public record ApiError(String code, String message, List<FieldErrorDetail> details) {

  public ApiError {
    details = details == null ? List.of() : List.copyOf(details);
  }

  public static ApiError of(String code, String message) {
    return new ApiError(code, message, List.of());
  }
}
