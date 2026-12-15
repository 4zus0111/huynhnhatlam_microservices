package com.bhms.billing.messaging;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.bhms.common.event.ContractEventPayload;
import com.bhms.common.event.EventEnvelope;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

class ContractEventConsumerTest {

  @Test
  void validate_validEvent_passes() {
    assertThatCode(() -> ContractEventConsumer.validate(event(payload(BigDecimal.TEN))))
        .doesNotThrowAnyException();
  }

  @Test
  void validate_negativeDeposit_rejectsWithoutRequeue() {
    assertThatThrownBy(() -> ContractEventConsumer.validate(event(payload(new BigDecimal("-1")))))
        .isInstanceOf(AmqpRejectAndDontRequeueException.class);
  }

  @Test
  void validate_missingPayload_rejectsWithoutRequeue() {
    assertThatThrownBy(() -> ContractEventConsumer.validate(event(null)))
        .isInstanceOf(AmqpRejectAndDontRequeueException.class);
  }

  private static EventEnvelope<ContractEventPayload> event(ContractEventPayload p) {
    return EventEnvelope.of("contract.activated", "rental-service", p);
  }

  private static ContractEventPayload payload(BigDecimal deposit) {
    return new ContractEventPayload(
        UUID.randomUUID(), "HD-1", UUID.randomUUID(), "P101", UUID.randomUUID(), "NT",
        UUID.randomUUID(), "An", null, LocalDate.of(2026, 3, 1), LocalDate.of(2027, 3, 1),
        BigDecimal.TEN, deposit);
  }
}
