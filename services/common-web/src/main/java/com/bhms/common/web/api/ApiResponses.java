package com.bhms.common.web.api;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.web.logging.TraceIds;

/** Builds envelopes with the current trace id. */
public final class ApiResponses {

  private ApiResponses() {}

  public static <T> ApiResponse<T> ok(T data) {
    return ApiResponse.ok(data, TraceIds.current());
  }
}
