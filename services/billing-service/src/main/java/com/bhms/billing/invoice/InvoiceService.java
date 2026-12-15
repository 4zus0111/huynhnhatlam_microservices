package com.bhms.billing.invoice;

import com.bhms.common.event.ContractEventPayload;
import com.bhms.common.event.EventEnvelope;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reacts to contract events. Each handler is idempotent (processed_events + unique key). */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvoiceService {

  private final InvoiceRepository invoiceRepository;
  private final ProcessedEventRepository processedEventRepository;

  /** contract.activated: issue the deposit invoice (skipped when the deposit is zero). */
  @Transactional
  public void onContractActivated(EventEnvelope<ContractEventPayload> event) {
    if (alreadyProcessed(event)) return;
    ContractEventPayload p = event.payload();
    if (p.depositAmount().signum() > 0
        && invoiceRepository.findByContractIdAndType(p.contractId(), InvoiceType.DEPOSIT).isEmpty()) {
      invoiceRepository.save(depositInvoice(p));
      log.info("Issued deposit invoice for contract {}", p.contractNo());
    }
    markProcessed(event);
  }

  /** contract.terminated: cancel the deposit invoice if it was never paid. */
  @Transactional
  public void onContractTerminated(EventEnvelope<ContractEventPayload> event) {
    if (alreadyProcessed(event)) return;
    ContractEventPayload p = event.payload();
    invoiceRepository
        .findByContractIdAndType(p.contractId(), InvoiceType.DEPOSIT)
        .filter(i -> i.getStatus() == InvoiceStatus.ISSUED)
        .ifPresent(
            i -> {
              i.setStatus(InvoiceStatus.CANCELLED);
              log.info("Cancelled deposit invoice {}", i.getInvoiceNo());
            });
    markProcessed(event);
  }

  private boolean alreadyProcessed(EventEnvelope<?> event) {
    boolean seen = processedEventRepository.existsById(event.eventId());
    if (seen) log.info("Skipping duplicate event {}", event.eventId());
    return seen;
  }

  private void markProcessed(EventEnvelope<?> event) {
    processedEventRepository.save(new ProcessedEvent(event.eventId(), event.eventType()));
  }

  private static Invoice depositInvoice(ContractEventPayload p) {
    Invoice invoice = new Invoice();
    invoice.setInvoiceNo("DEP-" + p.contractNo());
    invoice.setContractId(p.contractId());
    invoice.setContractNo(p.contractNo());
    invoice.setTenantId(p.tenantId());
    invoice.setTenantName(p.tenantName());
    invoice.setRoomCode(p.roomCode());
    invoice.setPropertyName(p.propertyName());
    invoice.setType(InvoiceType.DEPOSIT);
    invoice.setAmount(p.depositAmount());
    invoice.setDueDate(p.startDate());
    invoice.setStatus(InvoiceStatus.ISSUED);
    return invoice;
  }
}
