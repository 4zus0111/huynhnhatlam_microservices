package com.bhms.common.event;

import java.time.Instant;
import java.util.UUID;

/** Envelope of every RabbitMQ domain event (exchange {@code bhms.events}). */
public record EventEnvelope<T>(
    UUID eventId,
    String eventType,
    int version,
    Instant occurredAt,
    String producer,
    T payload) {

  public static final String EXCHANGE = "bhms.events";
  public static final String DEAD_LETTER_EXCHANGE = "bhms.events.dlx";

  public static <T> EventEnvelope<T> of(String eventType, String producer, T payload) {
    return new EventEnvelope<>(UUID.randomUUID(), eventType, 1, Instant.now(), producer, payload);
  }
}
