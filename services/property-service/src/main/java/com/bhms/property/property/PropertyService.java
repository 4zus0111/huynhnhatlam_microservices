package com.bhms.property.property;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.property.dto.PropertyResponse;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PropertyService {

  private final PropertyRepository repository;

  public PageResponse<PropertyResponse> list(int page, int size) {
    return PageResponses.from(
        repository.findAll(PageResponses.pageable(page, size, Sort.by("code"))),
        PropertyResponse::from);
  }

  public PropertyResponse get(UUID id) {
    return PropertyResponse.from(getEntity(id));
  }

  /** Used by the room feature to resolve the owning property. */
  public Property getEntity(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.PROPERTY_NOT_FOUND));
  }
}
