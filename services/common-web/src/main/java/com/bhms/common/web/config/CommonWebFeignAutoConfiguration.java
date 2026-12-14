package com.bhms.common.web.config;

import com.bhms.common.security.HeaderNames;
import com.bhms.common.web.logging.TraceIds;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.util.StringUtils;

/** Adds {@code X-Internal-Api-Key} and propagates {@code X-Request-Id} on every Feign call. */
@AutoConfiguration
@ConditionalOnClass(RequestInterceptor.class)
@EnableConfigurationProperties(BhmsProperties.class)
public class CommonWebFeignAutoConfiguration {

  @Bean
  public RequestInterceptor internalCallInterceptor(BhmsProperties properties) {
    return template -> {
      template.header(HeaderNames.INTERNAL_API_KEY, properties.internal().apiKey());
      String traceId = TraceIds.current();
      if (StringUtils.hasText(traceId)) {
        template.header(HeaderNames.REQUEST_ID, traceId);
      }
    };
  }
}
