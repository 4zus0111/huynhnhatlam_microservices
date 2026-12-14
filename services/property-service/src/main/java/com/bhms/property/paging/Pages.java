package com.bhms.property.paging;

import com.bhms.common.api.PageResponse;
import java.util.List;

/** Slices an in-memory list into the standard {@link PageResponse}. */
public final class Pages {

  private Pages() {}

  public static <T> PageResponse<T> slice(List<T> all, int page, int size) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), PageResponse.MAX_SIZE);
    int from = (int) Math.min((long) safePage * safeSize, all.size());
    int to = Math.min(from + safeSize, all.size());
    int totalPages = (all.size() + safeSize - 1) / safeSize;
    return new PageResponse<>(all.subList(from, to), safePage, safeSize, all.size(), totalPages);
  }
}
