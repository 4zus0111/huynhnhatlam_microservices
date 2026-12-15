package com.bhms.billing.invoice;

import com.bhms.billing.invoice.dto.InvoiceResponse;
import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.common.web.api.PageResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/invoices")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class InvoiceController {

  private final InvoiceRepository invoiceRepository;

  @GetMapping
  public ApiResponse<PageResponse<InvoiceResponse>> list(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(
        PageResponses.from(
            invoiceRepository.findAll(
                PageResponses.pageable(page, size, Sort.by("createdAt").descending())),
            InvoiceResponse::from));
  }
}
