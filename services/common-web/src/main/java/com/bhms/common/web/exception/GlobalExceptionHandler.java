package com.bhms.common.web.exception;

import com.bhms.common.api.ApiError;
import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.FieldErrorDetail;
import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.error.ErrorCode;
import com.bhms.common.web.logging.TraceIds;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/** Single place that turns every exception into the error envelope. Never leaks internals. */
@RestControllerAdvice
public class GlobalExceptionHandler {

  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException ex) {
    return build(ex.errorCode(), ex.getMessage(), ex.details());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> handleBodyValidation(
      MethodArgumentNotValidException ex) {
    List<FieldErrorDetail> details =
        ex.getBindingResult().getAllErrors().stream()
            .map(
                error ->
                    new FieldErrorDetail(
                        error instanceof FieldError fieldError
                            ? fieldError.getField()
                            : error.getObjectName(),
                        error.getDefaultMessage()))
            .toList();
    return build(CommonErrorCode.VALIDATION_ERROR, details);
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ApiResponse<Void>> handleMethodValidation(
      HandlerMethodValidationException ex) {
    List<FieldErrorDetail> details =
        ex.getParameterValidationResults().stream()
            .flatMap(
                result -> {
                  String name = result.getMethodParameter().getParameterName();
                  String field = name == null ? "parameter" : name;
                  return result.getResolvableErrors().stream()
                      .map(error -> new FieldErrorDetail(field, error.getDefaultMessage()));
                })
            .toList();
    return build(CommonErrorCode.VALIDATION_ERROR, details);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
      ConstraintViolationException ex) {
    List<FieldErrorDetail> details =
        ex.getConstraintViolations().stream()
            .map(v -> new FieldErrorDetail(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
    return build(CommonErrorCode.VALIDATION_ERROR, details);
  }

  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<ApiResponse<Void>> handleMissingParameter(
      MissingServletRequestParameterException ex) {
    return build(
        CommonErrorCode.VALIDATION_ERROR,
        List.of(new FieldErrorDetail(ex.getParameterName(), "Parameter is required.")));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
      MethodArgumentTypeMismatchException ex) {
    return build(
        CommonErrorCode.VALIDATION_ERROR,
        List.of(new FieldErrorDetail(ex.getName(), "Parameter has an invalid value.")));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponse<Void>> handleUnreadable(HttpMessageNotReadableException ex) {
    return build(CommonErrorCode.VALIDATION_ERROR, "Malformed request body.", List.of());
  }

  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException ex) {
    return build(CommonErrorCode.RESOURCE_NOT_FOUND, List.of());
  }

  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<ApiResponse<Void>> handleMethodNotSupported(
      HttpRequestMethodNotSupportedException ex) {
    return build(CommonErrorCode.METHOD_NOT_ALLOWED, List.of());
  }

  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<ApiResponse<Void>> handleMediaType(HttpMediaTypeNotSupportedException ex) {
    return build(CommonErrorCode.UNSUPPORTED_MEDIA_TYPE, List.of());
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
    return build(CommonErrorCode.ACCESS_DENIED, List.of());
  }

  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException ex) {
    return build(CommonErrorCode.UNAUTHENTICATED, List.of());
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
    log.error("Unhandled exception", ex);
    return build(CommonErrorCode.INTERNAL_ERROR, List.of());
  }

  private ResponseEntity<ApiResponse<Void>> build(ErrorCode code, List<FieldErrorDetail> details) {
    return build(code, code.defaultMessage(), details);
  }

  private ResponseEntity<ApiResponse<Void>> build(
      ErrorCode code, String message, List<FieldErrorDetail> details) {
    ApiError error = new ApiError(code.code(), message, details);
    return ResponseEntity.status(code.httpStatus())
        .body(ApiResponse.failure(error, TraceIds.current()));
  }
}
