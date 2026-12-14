package com.bhms.common.web.config;

import com.bhms.common.error.CommonErrorCode;
import com.bhms.common.web.exception.GlobalExceptionHandler;
import com.bhms.common.web.logging.RequestIdFilter;
import com.bhms.common.web.security.GatewayHeaderAuthenticationFilter;
import com.bhms.common.web.security.InternalApiKeyFilter;
import com.bhms.common.web.security.JsonErrorWriter;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication.Type;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderNotFoundException;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Wires request-id, error envelope and gateway-header security for every servlet business service.
 * A service may replace the {@link SecurityFilterChain} by declaring its own bean.
 */
@AutoConfiguration(
    before = {SecurityAutoConfiguration.class, UserDetailsServiceAutoConfiguration.class})
@ConditionalOnWebApplication(type = Type.SERVLET)
@EnableConfigurationProperties(BhmsProperties.class)
@EnableMethodSecurity
public class CommonWebAutoConfiguration {

  @Bean
  public FilterRegistrationBean<RequestIdFilter> requestIdFilterRegistration() {
    FilterRegistrationBean<RequestIdFilter> registration =
        new FilterRegistrationBean<>(new RequestIdFilter());
    registration.setOrder(Ordered.HIGHEST_PRECEDENCE + 10);
    return registration;
  }

  @Bean
  @ConditionalOnMissingBean
  public GlobalExceptionHandler globalExceptionHandler() {
    return new GlobalExceptionHandler();
  }

  @Bean
  @ConditionalOnMissingBean
  public JsonErrorWriter jsonErrorWriter(ObjectMapper objectMapper) {
    return new JsonErrorWriter(objectMapper);
  }

  /**
   * Services never authenticate passwords by default; this prevents Spring Boot from creating a
   * generated in-memory user. identity-service declares its own manager.
   */
  @Bean
  @ConditionalOnMissingBean({
    AuthenticationManager.class,
    AuthenticationProvider.class,
    UserDetailsService.class
  })
  public AuthenticationManager noPasswordAuthenticationManager() {
    return authentication -> {
      throw new ProviderNotFoundException("Password authentication is not supported here.");
    };
  }

  @Bean
  @ConditionalOnMissingBean(SecurityFilterChain.class)
  public SecurityFilterChain bhmsSecurityFilterChain(
      HttpSecurity http, BhmsProperties properties, JsonErrorWriter errorWriter)
      throws Exception {
    String[] publicPaths = properties.security().publicPaths().toArray(String[]::new);

    http.csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .addFilterBefore(
            new InternalApiKeyFilter(properties.internal().apiKey(), errorWriter),
            UsernamePasswordAuthenticationFilter.class)
        .addFilterBefore(
            new GatewayHeaderAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
        .exceptionHandling(
            e ->
                e.authenticationEntryPoint(
                        (request, response, ex) ->
                            errorWriter.write(response, CommonErrorCode.UNAUTHENTICATED))
                    .accessDeniedHandler(
                        (request, response, ex) ->
                            errorWriter.write(response, CommonErrorCode.ACCESS_DENIED)))
        .authorizeHttpRequests(
            auth -> {
              auth.requestMatchers("/actuator/health/**", "/actuator/info").permitAll();
              auth.requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                  .permitAll();
              if (publicPaths.length > 0) {
                auth.requestMatchers(publicPaths).permitAll();
              }
              auth.requestMatchers("/internal/**").hasRole(InternalApiKeyFilter.INTERNAL_ROLE);
              auth.anyRequest().authenticated();
            });
    return http.build();
  }
}
