package com.bhms.common.web.exception;

import com.bhms.common.api.FieldErrorDetail;
import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.error.ErrorCode;
import java.util.List;

/** Business-rule violation; mapped to the error envelope using {@link ErrorCode#httpStatus()}. */
public class BusinessException extends RuntimeException {

  private final transient ErrorCode errorCode;
  private final transient List<FieldErrorDetail> details;

  public BusinessException(ErrorCode errorCode) {
    this(errorCode, errorCode.defaultMessage(), List.of());
  }

  public BusinessException(ErrorCode errorCode, String message) {
    this(errorCode, message, List.of());
  }

  public BusinessException(ErrorCode errorCode, String message, List<FieldErrorDetail> details) {
    super(message);
    this.errorCode = errorCode;
    this.details = details == null ? List.of() : List.copyOf(details);
  }

  public static BusinessException notFound(String message) {
    return new BusinessException(CommonErrorCode.RESOURCE_NOT_FOUND, message);
  }

  public ErrorCode errorCode() {
    return errorCode;
  }

  public List<FieldErrorDetail> details() {
    return details;
  }
}
