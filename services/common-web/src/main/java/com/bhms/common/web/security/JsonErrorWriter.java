package com.bhms.common.web.security;

import com.bhms.common.api.ApiError;
import com.bhms.common.api.ApiResponse;
import com.bhms.common.error.ErrorCode;
import com.bhms.common.web.logging.TraceIds;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Writes the error envelope from servlet filters / security handlers (outside MVC). */
public class JsonErrorWriter {

  private final ObjectMapper objectMapper;

  public JsonErrorWriter(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  public void write(HttpServletResponse response, ErrorCode code) throws IOException {
    response.setStatus(code.httpStatus());
    response.setContentType("application/json");
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    ApiResponse<Void> body =
        ApiResponse.failure(ApiError.of(code.code(), code.defaultMessage()), TraceIds.current());
    objectMapper.writeValue(response.getOutputStream(), body);
  }
}
