package com.bhms.rental.tenant;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.rental.tenant.dto.CreateTenantRequest;
import com.bhms.rental.tenant.dto.TenantResponse;
import com.bhms.rental.tenant.dto.UpdateTenantRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/tenants")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class TenantController {

  private final TenantService tenantService;

  @GetMapping
  public ApiResponse<PageResponse<TenantResponse>> list(
      @RequestParam(required = false) String q,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(tenantService.list(q, page, size));
  }

  @GetMapping("/{id}")
  public ApiResponse<TenantResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(tenantService.get(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<TenantResponse>> create(
      @Valid @RequestBody CreateTenantRequest request) {
    TenantResponse created = tenantService.create(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
    return ResponseEntity.created(location).body(ApiResponses.ok(created));
  }

  @PatchMapping("/{id}")
  public ApiResponse<TenantResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateTenantRequest request) {
    return ApiResponses.ok(tenantService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    tenantService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
