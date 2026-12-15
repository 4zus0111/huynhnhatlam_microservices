package com.bhms.property.property;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.property.property.dto.CreatePropertyRequest;
import com.bhms.property.property.dto.PropertyResponse;
import com.bhms.property.property.dto.UpdatePropertyRequest;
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
@RequestMapping("/api/v1/properties")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class PropertyController {

  private final PropertyService propertyService;

  @GetMapping
  public ApiResponse<PageResponse<PropertyResponse>> list(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
    return ApiResponses.ok(propertyService.list(page, size));
  }

  @GetMapping("/{id}")
  public ApiResponse<PropertyResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(propertyService.get(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<PropertyResponse>> create(
      @Valid @RequestBody CreatePropertyRequest request) {
    PropertyResponse created = propertyService.create(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
    return ResponseEntity.created(location).body(ApiResponses.ok(created));
  }

  @PatchMapping("/{id}")
  public ApiResponse<PropertyResponse> update(
      @PathVariable UUID id, @Valid @RequestBody UpdatePropertyRequest request) {
    return ApiResponses.ok(propertyService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    propertyService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
