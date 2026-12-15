package com.bhms.rental.config;

import com.bhms.common.event.EventEnvelope;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

  /** Shared durable topic exchange; routing keys are the event names (AGENTS.md section 9). */
  @Bean
  TopicExchange eventsExchange() {
    return ExchangeBuilder.topicExchange(EventEnvelope.EXCHANGE).durable(true).build();
  }

  /** Spring Boot's ObjectMapper already handles java.time (ISO strings). */
  @Bean
  MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
    return new Jackson2JsonMessageConverter(objectMapper);
  }
}
