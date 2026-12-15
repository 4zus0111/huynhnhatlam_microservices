package com.bhms.billing.invoice;

import static org.assertj.core.api.Assertions.assertThat;

import com.bhms.billing.IntegrationTest;
import com.bhms.common.event.ContractEventPayload;
import com.bhms.common.event.EventEnvelope;
import com.bhms.common.event.EventTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class InvoiceServiceTest extends IntegrationTest {

  @Autowired InvoiceService invoiceService;
  @Autowired InvoiceRepository invoiceRepository;
  @Autowired JdbcTemplate jdbcTemplate;

  @BeforeEach
  void clean() {
    jdbcTemplate.execute("TRUNCATE invoices, processed_events");
  }

  @Test
  void activated_issuesDepositInvoice() {
    ContractEventPayload payload = payload(new BigDecimal("3000000"));

    invoiceService.onContractActivated(event(EventTypes.CONTRACT_ACTIVATED, payload));

    Invoice invoice =
        invoiceRepository.findByContractIdAndType(payload.contractId(), InvoiceType.DEPOSIT).orElseThrow();
    assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.ISSUED);
    assertThat(invoice.getAmount()).isEqualByComparingTo("3000000");
    assertThat(invoice.getInvoiceNo()).isEqualTo("DEP-HD-202603-0001");
  }

  @Test
  void activated_sameEventTwice_createsOneInvoice() {
    EventEnvelope<ContractEventPayload> event =
        event(EventTypes.CONTRACT_ACTIVATED, payload(new BigDecimal("3000000")));

    invoiceService.onContractActivated(event);
    invoiceService.onContractActivated(event);

    assertThat(invoiceRepository.count()).isEqualTo(1);
  }

  @Test
  void activated_zeroDeposit_createsNoInvoice() {
    invoiceService.onContractActivated(event(EventTypes.CONTRACT_ACTIVATED, payload(BigDecimal.ZERO)));

    assertThat(invoiceRepository.count()).isZero();
  }

  @Test
  void terminated_cancelsUnpaidDepositInvoice() {
    ContractEventPayload payload = payload(new BigDecimal("3000000"));
    invoiceService.onContractActivated(event(EventTypes.CONTRACT_ACTIVATED, payload));

    invoiceService.onContractTerminated(event(EventTypes.CONTRACT_TERMINATED, payload));

    Invoice invoice =
        invoiceRepository.findByContractIdAndType(payload.contractId(), InvoiceType.DEPOSIT).orElseThrow();
    assertThat(invoice.getStatus()).isEqualTo(InvoiceStatus.CANCELLED);
  }

  private static EventEnvelope<ContractEventPayload> event(String type, ContractEventPayload p) {
    return EventEnvelope.of(type, "rental-service", p);
  }

  static ContractEventPayload payload(BigDecimal deposit) {
    return new ContractEventPayload(
        UUID.fromString("00000000-0000-0000-0000-000000000001"),
        "HD-202603-0001",
        UUID.randomUUID(),
        "P101",
        UUID.randomUUID(),
        "Nha tro Hoa Mai",
        UUID.randomUUID(),
        "Nguyen Van An",
        "an@example.com",
        LocalDate.of(2026, 3, 1),
        LocalDate.of(2027, 3, 1),
        new BigDecimal("3000000"),
        deposit);
  }
}
