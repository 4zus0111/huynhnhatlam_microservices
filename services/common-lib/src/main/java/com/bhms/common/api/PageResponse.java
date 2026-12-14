package com.bhms.common.api;

import java.util.List;

/** Paged payload placed in {@link ApiResponse#data()}. {@code page} is 0-based. */
public record PageResponse<T>(
    List<T> content, int page, int size, long totalElements, int totalPages) {

  public static final int DEFAULT_SIZE = 20;
  public static final int MAX_SIZE = 100;

  public PageResponse {
    content = content == null ? List.of() : List.copyOf(content);
  }
}
