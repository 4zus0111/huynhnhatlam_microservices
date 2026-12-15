package com.bhms.property.amenity;

import com.bhms.common.api.ApiResponse;
import com.bhms.common.web.api.ApiResponses;
import com.bhms.property.amenity.dto.AmenityRequest;
import com.bhms.property.amenity.dto.AmenityResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/amenities")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AmenityController {

  private final AmenityService amenityService;

  @GetMapping
  public ApiResponse<List<AmenityResponse>> list() {
    return ApiResponses.ok(amenityService.list());
  }

  @GetMapping("/{id}")
  public ApiResponse<AmenityResponse> get(@PathVariable UUID id) {
    return ApiResponses.ok(amenityService.get(id));
  }

  @PostMapping
  public ResponseEntity<ApiResponse<AmenityResponse>> create(
      @Valid @RequestBody AmenityRequest request) {
    AmenityResponse created = amenityService.create(request);
    URI location =
        ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{id}")
            .buildAndExpand(created.id())
            .toUri();
    return ResponseEntity.created(location).body(ApiResponses.ok(created));
  }

  @PatchMapping("/{id}")
  public ApiResponse<AmenityResponse> update(
      @PathVariable UUID id, @Valid @RequestBody AmenityRequest request) {
    return ApiResponses.ok(amenityService.update(id, request));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable UUID id) {
    amenityService.delete(id);
    return ResponseEntity.noContent().build();
  }
}
