package com.bhms.common.web.security;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.BusinessException;
import java.util.Optional;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Access to the caller of the current request. */
public final class SecurityUtils {

  private SecurityUtils() {}

  public static Optional<CurrentUser> currentUser() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof CurrentUser user) {
      return Optional.of(user);
    }
    return Optional.empty();
  }

  public static CurrentUser requireCurrentUser() {
    return currentUser().orElseThrow(() -> new BusinessException(CommonErrorCode.UNAUTHENTICATED));
  }
}
