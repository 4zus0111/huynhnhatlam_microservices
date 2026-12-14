package com.bhms.property.property;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.property.property.dto.PropertyResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/properties")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PropertyController {

  private final PropertyService propertyService;

  @GetMapping
  public ApiResponse<PageResponse<PropertyResponse>> list(
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(propertyService.list(page, size));
  }

  @GetMapping("/{id}")
  public ApiResponse<PropertyResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(propertyService.get(id));
  }
}
