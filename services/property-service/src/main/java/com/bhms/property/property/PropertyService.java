package com.bhms.property.property;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.paging.Pages;
import com.bhms.property.property.dto.PropertyResponse;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PropertyService {

  private final PropertyRepository repository;

  public PageResponse<PropertyResponse> list(int page, int size) {
    List<PropertyResponse> all =
        repository.findAll().stream().map(PropertyService::toResponse).toList();
    return Pages.slice(all, page, size);
  }

  public PropertyResponse get(UUID id) {
    return toResponse(getEntity(id));
  }

  /** Used by the room feature to resolve the owning property. */
  public Property getEntity(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.PROPERTY_NOT_FOUND));
  }

  private static PropertyResponse toResponse(Property p) {
    return new PropertyResponse(
        p.id(), p.code(), p.name(), p.address(), p.electricityUnitPrice(), p.waterUnitPrice());
  }
}
