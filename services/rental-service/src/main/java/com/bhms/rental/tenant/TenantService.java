package com.bhms.rental.tenant;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.contract.ContractRepository;
import com.bhms.rental.contract.ContractStatus;
import com.bhms.rental.exception.RentalErrorCode;
import com.bhms.rental.tenant.dto.CreateTenantRequest;
import com.bhms.rental.tenant.dto.TenantResponse;
import com.bhms.rental.tenant.dto.UpdateTenantRequest;
import java.util.EnumSet;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TenantService {

  private final TenantRepository repository;
  private final ContractRepository contractRepository;

  /** {@code q} matches name, phone or ID number (case-insensitive, contains). */
  public PageResponse<TenantResponse> list(String q, int page, int size) {
    Specification<Tenant> spec = (root, query, cb) -> cb.conjunction();
    if (q != null && !q.isBlank()) {
      String pattern = "%" + escapeLike(q.trim().toLowerCase()) + "%";
      spec =
          (root, query, cb) ->
              cb.or(
                  cb.like(cb.lower(root.get("fullName")), pattern, '\\'),
                  cb.like(cb.lower(root.get("phone")), pattern, '\\'),
                  cb.like(cb.lower(root.get("idNumber")), pattern, '\\'));
    }
    return PageResponses.from(
        repository.findAll(spec, PageResponses.pageable(page, size, Sort.by("fullName"))),
        TenantResponse::from);
  }

  public TenantResponse get(UUID id) {
    return TenantResponse.from(getEntity(id));
  }

  @Transactional
  public TenantResponse create(CreateTenantRequest request) {
    if (repository.existsByIdNumber(request.idNumber())) {
      throw new BusinessException(RentalErrorCode.TENANT_ID_NUMBER_DUPLICATED);
    }
    Tenant tenant = new Tenant();
    tenant.setFullName(request.fullName());
    tenant.setPhone(request.phone());
    tenant.setEmail(request.email());
    tenant.setDateOfBirth(request.dateOfBirth());
    tenant.setGender(request.gender());
    tenant.setIdNumber(request.idNumber());
    tenant.setIdIssueDate(request.idIssueDate());
    tenant.setIdIssuePlace(request.idIssuePlace());
    tenant.setPermanentAddress(request.permanentAddress());
    tenant.setOccupation(request.occupation());
    tenant.setEmergencyContactName(request.emergencyContactName());
    tenant.setEmergencyContactPhone(request.emergencyContactPhone());
    tenant.setEmergencyContactRelation(request.emergencyContactRelation());
    return TenantResponse.from(repository.save(tenant));
  }

  @Transactional
  public TenantResponse update(UUID id, UpdateTenantRequest request) {
    Tenant tenant = getEntity(id);
    if (request.idNumber() != null && !request.idNumber().equals(tenant.getIdNumber())) {
      if (repository.existsByIdNumberAndIdNot(request.idNumber(), id)) {
        throw new BusinessException(RentalErrorCode.TENANT_ID_NUMBER_DUPLICATED);
      }
      tenant.setIdNumber(request.idNumber());
    }
    if (request.fullName() != null) tenant.setFullName(request.fullName());
    if (request.phone() != null) tenant.setPhone(request.phone());
    if (request.email() != null) tenant.setEmail(request.email());
    if (request.dateOfBirth() != null) tenant.setDateOfBirth(request.dateOfBirth());
    if (request.gender() != null) tenant.setGender(request.gender());
    if (request.idIssueDate() != null) tenant.setIdIssueDate(request.idIssueDate());
    if (request.idIssuePlace() != null) tenant.setIdIssuePlace(request.idIssuePlace());
    if (request.permanentAddress() != null) tenant.setPermanentAddress(request.permanentAddress());
    if (request.occupation() != null) tenant.setOccupation(request.occupation());
    if (request.emergencyContactName() != null) {
      tenant.setEmergencyContactName(request.emergencyContactName());
    }
    if (request.emergencyContactPhone() != null) {
      tenant.setEmergencyContactPhone(request.emergencyContactPhone());
    }
    if (request.emergencyContactRelation() != null) {
      tenant.setEmergencyContactRelation(request.emergencyContactRelation());
    }
    return TenantResponse.from(tenant);
  }

  @Transactional
  public void delete(UUID id) {
    Tenant tenant = getEntity(id);
    if (contractRepository.existsByPrimaryTenantIdAndStatusIn(
        id, EnumSet.of(ContractStatus.DRAFT, ContractStatus.ACTIVE))) {
      throw new BusinessException(RentalErrorCode.TENANT_HAS_OPEN_CONTRACT);
    }
    repository.delete(tenant);
  }

  public Tenant getEntity(UUID id) {
    return repository
        .findById(id)
        .orElseThrow(() -> new BusinessException(RentalErrorCode.TENANT_NOT_FOUND));
  }

  private static String escapeLike(String value) {
    return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
  }
}
