package com.bhms.rental.messaging;

import com.bhms.common.event.ContractEventPayload;
import com.bhms.common.event.EventEnvelope;
import com.bhms.common.event.EventTypes;
import com.bhms.rental.contract.Contract;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Publishes contract events. Called only after the contract change is committed. A broker outage
 * must not undo a business change that already happened, so failures are logged, not thrown
 * (an outbox table would make this reliable; out of scope for this lab).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContractEventPublisher {

  static final String PRODUCER = "rental-service";

  private final RabbitTemplate rabbitTemplate;

  public void contractActivated(Contract contract) {
    publish(EventTypes.CONTRACT_ACTIVATED, contract);
  }

  public void contractTerminated(Contract contract) {
    publish(EventTypes.CONTRACT_TERMINATED, contract);
  }

  private void publish(String eventType, Contract contract) {
    EventEnvelope<ContractEventPayload> event =
        EventEnvelope.of(eventType, PRODUCER, toPayload(contract));
    try {
      rabbitTemplate.convertAndSend(EventEnvelope.EXCHANGE, eventType, event);
      log.info("Published {} for contract {} (eventId={})", eventType, contract.getContractNo(), event.eventId());
    } catch (AmqpException ex) {
      log.error("Could not publish {} for contract {}", eventType, contract.getContractNo(), ex);
    }
  }

  static ContractEventPayload toPayload(Contract c) {
    return new ContractEventPayload(
        c.getId(),
        c.getContractNo(),
        c.getRoomId(),
        c.getRoomCode(),
        c.getPropertyId(),
        c.getPropertyName(),
        c.getPrimaryTenant().getId(),
        c.getPrimaryTenant().getFullName(),
        c.getPrimaryTenant().getEmail(),
        c.getStartDate(),
        c.getEndDate(),
        c.getMonthlyRent(),
        c.getDepositAmount());
  }
}
