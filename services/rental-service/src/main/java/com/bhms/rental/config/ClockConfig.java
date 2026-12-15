package com.bhms.rental.config;

import java.time.Clock;
import java.time.ZoneId;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Business time zone for contract numbers and date rules; tests replace the bean. */
@Configuration
public class ClockConfig {

  public static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

  @Bean
  public Clock clock() {
    return Clock.system(BUSINESS_ZONE);
  }
}
