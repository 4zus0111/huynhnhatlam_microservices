package com.bhms.common.web.api;

import com.bhms.common.api.PageResponse;
import java.util.function.Function;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Converts Spring Data pages to the standard envelope payload and clamps client paging input. */
public final class PageResponses {

  private PageResponses() {}

  public static Pageable pageable(int page, int size, Sort sort) {
    int safePage = Math.max(page, 0);
    int safeSize = Math.min(Math.max(size, 1), PageResponse.MAX_SIZE);
    return PageRequest.of(safePage, safeSize, sort);
  }

  public static <S, T> PageResponse<T> from(Page<S> page, Function<S, T> mapper) {
    return new PageResponse<>(
        page.getContent().stream().map(mapper).toList(),
        page.getNumber(),
        page.getSize(),
        page.getTotalElements(),
        page.getTotalPages());
  }
}
