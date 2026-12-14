package com.bhms.common.security;

/** Header names used between gateway and services. */
public final class HeaderNames {

  public static final String USER_ID = "X-User-Id";
  public static final String USER_EMAIL = "X-User-Email";
  public static final String USER_ROLES = "X-User-Roles";
  public static final String REQUEST_ID = "X-Request-Id";
  public static final String INTERNAL_API_KEY = "X-Internal-Api-Key";

  /** Prefix of every identity header the gateway must strip from client requests. */
  public static final String USER_HEADER_PREFIX = "X-User-";

  private HeaderNames() {}
}
