package com.bhms.property.property;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.property.exception.PropertyErrorCode;
import com.bhms.property.property.dto.CreatePropertyRequest;
import com.bhms.property.property.dto.PropertyResponse;
import com.bhms.property.property.dto.UpdatePropertyRequest;
import com.bhms.property.room.RoomRepository;
import com.bhms.property.room.RoomStatus;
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
  private final RoomRepository roomRepository;

  public PageResponse<PropertyResponse> list(int page, int size) {
    return PageResponses.from(
        repository.findAll(PageResponses.pageable(page, size, Sort.by("code"))),
        PropertyResponse::from);
  }

  public PropertyResponse get(UUID id) {
    return PropertyResponse.from(getEntity(id));
  }

  @Transactional
  public PropertyResponse create(CreatePropertyRequest request) {
    if (repository.existsByCode(request.code())) {
      throw new BusinessException(PropertyErrorCode.PROPERTY_CODE_DUPLICATED);
    }
    Property property = new Property();
    property.setCode(request.code());
    property.setName(request.name());
    property.setAddress(request.address());
    property.setWard(request.ward());
    property.setDistrict(request.district());
    property.setProvince(request.province());
    property.setDescription(request.description());
    property.setElectricityUnitPrice(request.electricityUnitPrice());
    property.setWaterUnitPrice(request.waterUnitPrice());
    property.setBankId(request.bankId());
    property.setBankAccountNo(request.bankAccountNo());
    property.setBankAccountName(request.bankAccountName());
    return PropertyResponse.from(repository.save(property));
  }

  /** Price changes only affect future invoices because invoices snapshot prices. */
  @Transactional
  public PropertyResponse update(UUID id, UpdatePropertyRequest request) {
    Property property = getEntity(id);
    if (request.code() != null && !request.code().equals(property.getCode())) {
      if (repository.existsByCodeAndIdNot(request.code(), id)) {
        throw new BusinessException(PropertyErrorCode.PROPERTY_CODE_DUPLICATED);
      }
      property.setCode(request.code());
    }
    if (request.name() != null) property.setName(request.name());
    if (request.address() != null) property.setAddress(request.address());
    if (request.ward() != null) property.setWard(request.ward());
    if (request.district() != null) property.setDistrict(request.district());
    if (request.province() != null) property.setProvince(request.province());
    if (request.description() != null) property.setDescription(request.description());
    if (request.electricityUnitPrice() != null) {
      property.setElectricityUnitPrice(request.electricityUnitPrice());
    }
    if (request.waterUnitPrice() != null) property.setWaterUnitPrice(request.waterUnitPrice());
    if (request.bankId() != null) property.setBankId(request.bankId());
    if (request.bankAccountNo() != null) property.setBankAccountNo(request.bankAccountNo());
    if (request.bankAccountName() != null) property.setBankAccountName(request.bankAccountName());
    return PropertyResponse.from(property);
  }

  /** Soft-deletes the property and its rooms; refused while any room is occupied. */
  @Transactional
  public void delete(UUID id) {
    Property property = getEntity(id);
    if (roomRepository.existsByPropertyIdAndStatus(id, RoomStatus.OCCUPIED)) {
      throw new BusinessException(PropertyErrorCode.PROPERTY_HAS_OCCUPIED_ROOMS);
    }
    roomRepository.deleteAll(roomRepository.findAllByPropertyId(id));
    repository.delete(property);
  }

  /** Used by the room feature to resolve the owning property. */
  public Property getEntity(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new BusinessException(PropertyErrorCode.PROPERTY_NOT_FOUND));
  }
}
