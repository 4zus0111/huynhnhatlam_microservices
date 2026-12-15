package com.bhms.rental.contract;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.rental.contract.dto.RoomAvailabilityResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/contracts")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class ContractController {

  private final ContractService contractService;

  @GetMapping("/rooms/{roomId}/availability")
  public ApiResponse<RoomAvailabilityResponse> roomAvailability(@PathVariable UUID roomId) {
    return ApiResponses.ok(contractService.checkRoomAvailability(roomId));
  }
}
