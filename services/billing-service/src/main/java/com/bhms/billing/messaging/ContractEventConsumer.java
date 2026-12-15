package com.bhms.billing.messaging;

import com.bhms.billing.config.RabbitConfig;
import com.bhms.billing.invoice.InvoiceService;
import com.bhms.common.event.ContractEventPayload;
import com.bhms.common.event.EventEnvelope;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContractEventConsumer {

  private final InvoiceService invoiceService;

  @RabbitListener(queues = RabbitConfig.ACTIVATED_QUEUE)
  public void onActivated(EventEnvelope<ContractEventPayload> event) {
    log.info("Received {} {} on {}", event.eventType(), event.eventId(), Thread.currentThread().getName());
    validate(event);
    invoiceService.onContractActivated(event);
  }

  @RabbitListener(queues = RabbitConfig.TERMINATED_QUEUE)
  public void onTerminated(EventEnvelope<ContractEventPayload> event) {
    log.info("Received {} {} on {}", event.eventType(), event.eventId(), Thread.currentThread().getName());
    validate(event);
    invoiceService.onContractTerminated(event);
  }

  /** Invalid data never becomes valid by retrying: reject straight to the dead-letter queue. */
  static void validate(EventEnvelope<ContractEventPayload> event) {
    ContractEventPayload p = event == null ? null : event.payload();
    if (event == null
        || event.eventId() == null
        || p == null
        || p.contractId() == null
        || p.tenantId() == null
        || p.contractNo() == null
        || p.startDate() == null
        || p.depositAmount() == null
        || p.depositAmount().signum() < 0) {
      throw new AmqpRejectAndDontRequeueException("Invalid contract event: " + event);
    }
  }
}
