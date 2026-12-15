package com.bhms.billing.config;

import com.bhms.common.event.EventEnvelope;
import com.bhms.common.event.EventTypes;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Topology owned by the consumer: queue per event, bound to the topic exchange by routing key.
 * Messages that fail 3 times (or are unreadable) are dead-lettered to "<queue>.dlq".
 */
@Configuration
public class RabbitConfig {

  public static final String ACTIVATED_QUEUE = "billing.contract-activated";
  public static final String TERMINATED_QUEUE = "billing.contract-terminated";

  @Bean
  TopicExchange eventsExchange() {
    return ExchangeBuilder.topicExchange(EventEnvelope.EXCHANGE).durable(true).build();
  }

  @Bean
  DirectExchange deadLetterExchange() {
    return ExchangeBuilder.directExchange(EventEnvelope.DEAD_LETTER_EXCHANGE).durable(true).build();
  }

  @Bean
  Queue activatedQueue() {
    return mainQueue(ACTIVATED_QUEUE);
  }

  @Bean
  Queue activatedDlq() {
    return QueueBuilder.durable(ACTIVATED_QUEUE + ".dlq").build();
  }

  @Bean
  Queue terminatedQueue() {
    return mainQueue(TERMINATED_QUEUE);
  }

  @Bean
  Queue terminatedDlq() {
    return QueueBuilder.durable(TERMINATED_QUEUE + ".dlq").build();
  }

  @Bean
  Binding activatedBinding() {
    return BindingBuilder.bind(activatedQueue())
        .to(eventsExchange())
        .with(EventTypes.CONTRACT_ACTIVATED);
  }

  @Bean
  Binding terminatedBinding() {
    return BindingBuilder.bind(terminatedQueue())
        .to(eventsExchange())
        .with(EventTypes.CONTRACT_TERMINATED);
  }

  @Bean
  Binding activatedDlqBinding() {
    return BindingBuilder.bind(activatedDlq())
        .to(deadLetterExchange())
        .with(ACTIVATED_QUEUE + ".dlq");
  }

  @Bean
  Binding terminatedDlqBinding() {
    return BindingBuilder.bind(terminatedDlq())
        .to(deadLetterExchange())
        .with(TERMINATED_QUEUE + ".dlq");
  }

  @Bean
  MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
    return new Jackson2JsonMessageConverter(objectMapper);
  }

  private static Queue mainQueue(String name) {
    return QueueBuilder.durable(name)
        .deadLetterExchange(EventEnvelope.DEAD_LETTER_EXCHANGE)
        .deadLetterRoutingKey(name + ".dlq")
        .build();
  }
}
