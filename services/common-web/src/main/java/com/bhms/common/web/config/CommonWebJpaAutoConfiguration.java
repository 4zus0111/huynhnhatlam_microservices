package com.bhms.common.web.config;

import com.bhms.common.web.audit.CurrentAuditor;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/** Enables JPA auditing only in services that include Spring Data JPA and a datasource. */
@AutoConfiguration(
    afterName = "org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration")
@ConditionalOnClass({EntityManagerFactory.class, AuditorAware.class})
@ConditionalOnBean(EntityManagerFactory.class)
@EnableJpaAuditing(auditorAwareRef = "currentAuditor")
public class CommonWebJpaAutoConfiguration {

  @Bean
  public AuditorAware<String> currentAuditor() {
    return new CurrentAuditor();
  }
}
