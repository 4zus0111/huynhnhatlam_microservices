package com.bhms.common.web.security;

import com.bhms.common.security.Roles;
import java.util.Set;
import java.util.UUID;

/** Authenticated caller, built from the trusted gateway headers. */
public record CurrentUser(UUID id, String email, Set<String> roles) {

  public CurrentUser {
    roles = roles == null ? Set.of() : Set.copyOf(roles);
  }

  public boolean hasRole(String role) {
    return roles.contains(role);
  }

  public boolean isAdmin() {
    return hasRole(Roles.ADMIN);
  }
}
