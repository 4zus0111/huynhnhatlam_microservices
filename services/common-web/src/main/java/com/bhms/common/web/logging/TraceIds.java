package com.bhms.common.web.logging;

import org.slf4j.MDC;

/** Access to the current request's trace id (stored in the SLF4J MDC by {@link RequestIdFilter}). */
public final class TraceIds {

  public static final String MDC_KEY = "traceId";

  private TraceIds() {}

  /** Returns the current trace id, or {@code null} outside a request. */
  public static String current() {
    return MDC.get(MDC_KEY);
  }
}
