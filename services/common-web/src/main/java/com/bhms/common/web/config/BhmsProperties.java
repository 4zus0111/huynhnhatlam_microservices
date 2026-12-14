package com.bhms.common.web.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Shared settings.
 *
 * <ul>
 *   <li>{@code bhms.internal.api-key} - value required in {@code X-Internal-Api-Key} for
 *       {@code /internal/**}
 *   <li>{@code bhms.security.public-paths} - Ant patterns reachable without authentication
 * </ul>
 */
@ConfigurationProperties(prefix = "bhms")
public record BhmsProperties(Internal internal, Security security) {

  public BhmsProperties {
    internal = internal == null ? new Internal("") : internal;
    security = security == null ? new Security(List.of()) : security;
  }

  public record Internal(String apiKey) {
    public Internal {
      apiKey = apiKey == null ? "" : apiKey;
    }
  }

  public record Security(List<String> publicPaths) {
    public Security {
      publicPaths = publicPaths == null ? List.of() : List.copyOf(publicPaths);
    }
  }
}
