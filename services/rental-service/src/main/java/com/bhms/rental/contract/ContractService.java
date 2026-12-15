package com.bhms.rental.contract;

import com.bhms.common.api.PageResponse;
import com.bhms.common.web.api.PageResponses;
import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.contract.dto.ContractResponse;
import com.bhms.rental.contract.dto.CreateContractRequest;
import com.bhms.rental.contract.dto.RoomAvailabilityResponse;
import com.bhms.rental.contract.dto.UpdateContractRequest;
import com.bhms.rental.exception.RentalErrorCode;
import com.bhms.rental.messaging.ContractEventPublisher;
import com.bhms.rental.tenant.TenantRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Contract use cases. {@link #create} is deliberately not transactional: it calls
 * property-service first and only then persists (no remote call inside a transaction).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ContractService {

  private static final String ROOM_AVAILABLE = "AVAILABLE";
  /** Statuses that block a room's date range for another contract. */
  static final Set<ContractStatus> BLOCKING_STATUSES =
      EnumSet.of(ContractStatus.DRAFT, ContractStatus.ACTIVE);

  private final ContractRepository contractRepository;
  private final TenantRepository tenantRepository;
  private final PropertyGateway propertyGateway;
  private final Clock clock;
  private final ContractEventPublisher eventPublisher;

  /** Asks property-service whether a room can take a new contract. */
  public RoomAvailabilityResponse checkRoomAvailability(UUID roomId) {
    PropertyRoomView room = propertyGateway.getRoom(roomId);
    return new RoomAvailabilityResponse(
        room.id(),
        room.code(),
        room.propertyName(),
        room.status(),
        ROOM_AVAILABLE.equals(room.status()));
  }

  @Transactional(readOnly = true)
  public PageResponse<ContractResponse> list(
      ContractStatus status, UUID roomId, UUID tenantId, int page, int size) {
    Specification<Contract> spec =
        (root, query, cb) -> {
          List<Predicate> predicates = new ArrayList<>();
          if (status != null) predicates.add(cb.equal(root.get("status"), status));
          if (roomId != null) predicates.add(cb.equal(root.get("roomId"), roomId));
          if (tenantId != null) {
            predicates.add(cb.equal(root.get("primaryTenant").get("id"), tenantId));
          }
          return cb.and(predicates.toArray(Predicate[]::new));
        };
    return PageResponses.from(
        contractRepository.findAll(
            spec, PageResponses.pageable(page, size, Sort.by("createdAt").descending())),
        ContractResponse::from);
  }

  @Transactional(readOnly = true)
  public ContractResponse get(UUID id) {
    return ContractResponse.from(getEntity(id));
  }

  public ContractResponse create(CreateContractRequest request) {
    validatePeriod(request.startDate(), request.endDate());
    if (!tenantRepository.existsById(request.primaryTenantId())) {
      throw new BusinessException(RentalErrorCode.TENANT_NOT_FOUND);
    }
    PropertyRoomView room = propertyGateway.getRoom(request.roomId());
    if (!ROOM_AVAILABLE.equals(room.status())) {
      throw new BusinessException(RentalErrorCode.ROOM_NOT_AVAILABLE);
    }
    if (contractRepository.existsOverlap(
        request.roomId(), BLOCKING_STATUSES, request.startDate(), request.endDate())) {
      throw new BusinessException(RentalErrorCode.CONTRACT_OVERLAP);
    }

    Contract contract = new Contract();
    contract.setContractNo(nextContractNo());
    contract.setRoomId(room.id());
    contract.setPropertyId(room.propertyId());
    contract.setRoomCode(room.code());
    contract.setPropertyName(room.propertyName());
    contract.setPropertyAddress(room.propertyAddress());
    contract.setPrimaryTenant(tenantRepository.getReferenceById(request.primaryTenantId()));
    contract.setStartDate(request.startDate());
    contract.setEndDate(request.endDate());
    contract.setMonthlyRent(request.monthlyRent());
    contract.setDepositAmount(request.depositAmount());
    contract.setInitialElectricIndex(request.initialElectricIndex());
    contract.setInitialWaterIndex(request.initialWaterIndex());
    contract.setTerms(request.terms());
    contract.setStatus(ContractStatus.DRAFT);
    return get(contractRepository.save(contract).getId());
  }

  @Transactional
  public ContractResponse update(UUID id, UpdateContractRequest request) {
    Contract contract = getEntity(id);
    if (contract.getStatus() != ContractStatus.DRAFT) {
      throw new BusinessException(RentalErrorCode.CONTRACT_NOT_EDITABLE);
    }
    LocalDate start = request.startDate() != null ? request.startDate() : contract.getStartDate();
    LocalDate end = request.endDate() != null ? request.endDate() : contract.getEndDate();
    validatePeriod(start, end);
    if (contractRepository.existsOverlapExcluding(
        contract.getRoomId(), BLOCKING_STATUSES, start, end, id)) {
      throw new BusinessException(RentalErrorCode.CONTRACT_OVERLAP);
    }
    if (request.primaryTenantId() != null
        && !request.primaryTenantId().equals(contract.getPrimaryTenant().getId())) {
      if (!tenantRepository.existsById(request.primaryTenantId())) {
        throw new BusinessException(RentalErrorCode.TENANT_NOT_FOUND);
      }
      contract.setPrimaryTenant(tenantRepository.getReferenceById(request.primaryTenantId()));
    }
    contract.setStartDate(start);
    contract.setEndDate(end);
    if (request.monthlyRent() != null) contract.setMonthlyRent(request.monthlyRent());
    if (request.depositAmount() != null) contract.setDepositAmount(request.depositAmount());
    if (request.initialElectricIndex() != null) {
      contract.setInitialElectricIndex(request.initialElectricIndex());
    }
    if (request.initialWaterIndex() != null) {
      contract.setInitialWaterIndex(request.initialWaterIndex());
    }
    if (request.terms() != null) contract.setTerms(request.terms());
    return ContractResponse.from(contract);
  }

  /**
   * DRAFT -> ACTIVE. Occupies the room in property-service first (compare-and-set AVAILABLE ->
   * OCCUPIED), then flips the contract; if that fails the room is released again.
   */
  public ContractResponse activate(UUID id) {
    Contract contract = getEntity(id);
    requireStatus(contract, ContractStatus.DRAFT);
    propertyGateway.changeRoomStatus(contract.getRoomId(), "AVAILABLE", "OCCUPIED");
    try {
      requireTransition(id, ContractStatus.DRAFT, ContractStatus.ACTIVE);
    } catch (RuntimeException ex) {
      releaseQuietly(contract.getRoomId());
      throw ex;
    }
    Contract activated = getEntity(id);
    eventPublisher.contractActivated(activated);
    return ContractResponse.from(activated);
  }

  /**
   * ACTIVE -> TERMINATED. Ends the contract, then frees the room; if the room cannot be freed the
   * contract is put back to ACTIVE so both services stay consistent.
   */
  public ContractResponse terminate(UUID id) {
    Contract contract = getEntity(id);
    requireStatus(contract, ContractStatus.ACTIVE);
    requireTransition(id, ContractStatus.ACTIVE, ContractStatus.TERMINATED);
    try {
      propertyGateway.changeRoomStatus(contract.getRoomId(), "OCCUPIED", "AVAILABLE");
    } catch (RuntimeException ex) {
      contractRepository.transitionStatus(id, ContractStatus.TERMINATED, ContractStatus.ACTIVE);
      throw ex;
    }
    Contract terminated = getEntity(id);
    eventPublisher.contractTerminated(terminated);
    return ContractResponse.from(terminated);
  }

  private void requireStatus(Contract contract, ContractStatus expected) {
    if (contract.getStatus() != expected) {
      throw new BusinessException(RentalErrorCode.CONTRACT_INVALID_STATE);
    }
  }

  private void requireTransition(UUID id, ContractStatus from, ContractStatus to) {
    if (contractRepository.transitionStatus(id, from, to) != 1) {
      throw new BusinessException(RentalErrorCode.CONTRACT_INVALID_STATE);
    }
  }

  private void releaseQuietly(UUID roomId) {
    try {
      propertyGateway.changeRoomStatus(roomId, "OCCUPIED", "AVAILABLE");
    } catch (RuntimeException ex) {
      log.error("Could not release room {} after a failed activation; fix it manually", roomId);
    }
  }

  private Contract getEntity(UUID id) {
    return contractRepository
        .findWithTenantById(id)
        .orElseThrow(() -> new BusinessException(RentalErrorCode.CONTRACT_NOT_FOUND));
  }

  private static void validatePeriod(LocalDate start, LocalDate end) {
    if (!end.isAfter(start)) {
      throw new BusinessException(RentalErrorCode.CONTRACT_INVALID_PERIOD);
    }
  }

  /** Format {@code HD-YYYYMM-0001}; the counter comes from a database sequence. */
  private String nextContractNo() {
    String month = YearMonth.now(clock).toString().replace("-", "");
    return String.format("HD-%s-%04d", month, contractRepository.nextContractSequence());
  }
}
