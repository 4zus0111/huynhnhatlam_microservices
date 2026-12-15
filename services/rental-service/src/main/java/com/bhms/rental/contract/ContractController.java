package com.bhms.rental.contract;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.rental.contract.dto.ContractResponse;
import com.bhms.rental.contract.dto.CreateContractRequest;
import com.bhms.rental.contract.dto.RoomAvailabilityResponse;
import com.bhms.rental.contract.dto.UpdateContractRequest;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/v1/contracts")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ContractController {

  private final ContractService contractService;

  @GetMapping
  public ApiResponse<PageResponse<ContractResponse>> list(
      @RequestParam(required = false) ContractStatus status,
      @RequestParam(required = false) UUID roomId,
      @RequestParam(required = false) UUID tenantId,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(contractService.list(status, roomId, tenantId, page, size));
  }

  @GetMapping("/{id}")
  public ApiResponse<ContractResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(contractService.get(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<ContractResponse>> create(
      @Valid @RequestBody CreateContractRequest request) {
    ContractResponse created = contractService.create(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
    return ResponseEntity.created(location).body(ApiResponses.ok(created));
  }

  @PatchMapping("/{id}")
  public ApiResponse<ContractResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdateContractRequest request) {
    return ApiResponses.ok(contractService.update(id, request));
  }

  @PostMapping("/{id}/activate")
  public ApiResponse<ContractResponse> activate(@PathVariable UUID id) {
    return ApiResponses.ok(contractService.activate(id));
  }

  @PostMapping("/{id}/terminate")
  public ApiResponse<ContractResponse> terminate(@PathVariable UUID id) {
    return ApiResponses.ok(contractService.terminate(id));
  }

  @GetMapping("/rooms/{roomId}/availability")
  public ApiResponse<RoomAvailabilityResponse> roomAvailability(@PathVariable UUID roomId) {
    return ApiResponses.ok(contractService.checkRoomAvailability(roomId));
  }
}
