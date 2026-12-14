package com.bhms.common.api;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.common.error.CommonErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApiResponseTest {

  @Test
  void ok_withData_setsSuccessAndNoError() {
    ApiResponse<String> response = ApiResponse.ok("x", "t1");

    assertThat(response.success()).isTrue();
    assertThat(response.data()).isEqualTo("x");
    assertThat(response.error()).isNull();
    assertThat(response.traceId()).isEqualTo("t1");
  }

  @Test
  void failure_withError_setsNoData() {
    ApiError error = ApiError.of(CommonErrorCode.CONFLICT.code(), "boom");

    ApiResponse<Object> response = ApiResponse.failure(error, "t2");

    assertThat(response.success()).isFalse();
    assertThat(response.data()).isNull();
    assertThat(response.error().details()).isEmpty();
  }

  @Test
  void apiError_withNullDetails_usesEmptyList() {
    assertThat(new ApiError("C", "m", null).details()).isEmpty();
  }

  @Test
  void pageResponse_withNullContent_usesEmptyList() {
    assertThat(new PageResponse<String>(null, 0, 20, 0, 0).content()).isEmpty();
    assertThat(new PageResponse<>(List.of("a"), 0, 20, 1, 1).content()).containsExactly("a");
  }
}
