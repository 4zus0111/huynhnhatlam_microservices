package com.bhms.common.web.audit;

import com.bhms.common.web.security.SecurityUtils;
import java.util.Optional;
import org.springframework.data.domain.AuditorAware;

/** Auditor = caller's user id, or {@code "system"} for schedulers and internal calls. */
public class CurrentAuditor implements AuditorAware<String> {

  public static final String SYSTEM = "system";

  @Override
  public Optional<String> getCurrentAuditor() {
    return Optional.of(
        SecurityUtils.currentUser().map(user -> user.id().toString()).orElse(SYSTEM));
  }
}
