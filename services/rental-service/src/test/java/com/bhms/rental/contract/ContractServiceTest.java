package com.bhms.rental.contract;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.bhms.common.web.exception.BusinessException;
import com.bhms.rental.client.PropertyGateway;
import com.bhms.rental.client.dto.PropertyRoomView;
import com.bhms.rental.contract.dto.CreateContractRequest;
import com.bhms.rental.exception.RentalErrorCode;
import com.bhms.rental.messaging.ContractEventPublisher;
import com.bhms.rental.tenant.Tenant;
import com.bhms.rental.tenant.TenantRepository;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class ContractServiceTest {

  private final ContractRepository contractRepository = mock(ContractRepository.class);
  private final TenantRepository tenantRepository = mock(TenantRepository.class);
  private final PropertyGateway gateway = mock(PropertyGateway.class);
  private final ContractEventPublisher publisher = mock(ContractEventPublisher.class);
  private final Clock clock =
      Clock.fixed(Instant.parse("2026-03-10T03:00:00Z"), ZoneId.of("Asia/Ho_Chi_Minh"));
  private final ContractService service =
      new ContractService(contractRepository, tenantRepository, gateway, clock, publisher);

  @Test
  void checkRoomAvailability_availableRoom_returnsAvailableTrue() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenReturn(view(id, "AVAILABLE"));

    var result = service.checkRoomAvailability(id);

    assertThat(result.available()).isTrue();
    assertThat(result.roomCode()).isEqualTo("P101");
    assertThat(result.propertyName()).isEqualTo("Nha tro Hoa Mai");
  }

  @Test
  void checkRoomAvailability_occupiedRoom_returnsAvailableFalse() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenReturn(view(id, "OCCUPIED"));

    assertThat(service.checkRoomAvailability(id).available()).isFalse();
  }

  @Test
  void checkRoomAvailability_roomNotFound_propagatesBusinessException() {
    UUID id = UUID.randomUUID();
    when(gateway.getRoom(id)).thenThrow(new BusinessException(RentalErrorCode.ROOM_NOT_FOUND));

    assertThatThrownBy(() -> service.checkRoomAvailability(id))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.errorCode()).isEqualTo(RentalErrorCode.ROOM_NOT_FOUND));
  }

  @Test
  void create_endNotAfterStart_throwsInvalidPeriodBeforeAnyCall() {
    var request = request(UUID.randomUUID(), LocalDate.of(2026, 4, 1), LocalDate.of(2026, 4, 1));

    assertThatThrownBy(() -> service.create(request))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.errorCode()).isEqualTo(RentalErrorCode.CONTRACT_INVALID_PERIOD));
    verify(gateway, never()).getRoom(any());
  }

  @Test
  void create_unknownTenant_throwsTenantNotFound() {
    var request = request(UUID.randomUUID(), LocalDate.of(2026, 4, 1), LocalDate.of(2027, 4, 1));
    when(tenantRepository.existsById(request.primaryTenantId())).thenReturn(false);

    assertThatThrownBy(() -> service.create(request))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.errorCode()).isEqualTo(RentalErrorCode.TENANT_NOT_FOUND));
  }

  @Test
  void create_roomNotAvailable_throwsRoomNotAvailable() {
    UUID roomId = UUID.randomUUID();
    var request = request(roomId, LocalDate.of(2026, 4, 1), LocalDate.of(2027, 4, 1));
    when(tenantRepository.existsById(request.primaryTenantId())).thenReturn(true);
    when(gateway.getRoom(roomId)).thenReturn(view(roomId, "OCCUPIED"));

    assertThatThrownBy(() -> service.create(request))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.errorCode()).isEqualTo(RentalErrorCode.ROOM_NOT_AVAILABLE));
    verify(contractRepository, never()).save(any());
  }

  @Test
  void create_overlappingContract_throwsOverlap() {
    UUID roomId = UUID.randomUUID();
    var request = request(roomId, LocalDate.of(2026, 4, 1), LocalDate.of(2027, 4, 1));
    when(tenantRepository.existsById(request.primaryTenantId())).thenReturn(true);
    when(gateway.getRoom(roomId)).thenReturn(view(roomId, "AVAILABLE"));
    when(contractRepository.existsOverlap(
            roomId,
            ContractService.BLOCKING_STATUSES,
            request.startDate(),
            request.endDate()))
        .thenReturn(true);

    assertThatThrownBy(() -> service.create(request))
        .isInstanceOfSatisfying(
            BusinessException.class,
            e -> assertThat(e.errorCode()).isEqualTo(RentalErrorCode.CONTRACT_OVERLAP));
    verify(contractRepository, never()).save(any());
  }

  private static CreateContractRequest request(UUID roomId, LocalDate start, LocalDate end) {
    return new CreateContractRequest(
        roomId,
        UUID.randomUUID(),
        start,
        end,
        new BigDecimal("1800000"),
        new BigDecimal("1800000"),
        100,
        50,
        null);
  }

  private static PropertyRoomView view(UUID id, String status) {
    return new PropertyRoomView(
        id,
        "P101",
        UUID.randomUUID(),
        "NT01",
        "Nha tro Hoa Mai",
        "12 Nguyen Van Cu",
        new BigDecimal("1800000"),
        2,
        status);
  }

  private Contract contract(UUID roomId, ContractStatus status) {
    Tenant tenant = new Tenant();
    tenant.setFullName("Nguyen Van A");
    Contract contract = new Contract();
    contract.setRoomId(roomId);
    contract.setStatus(status);
    contract.setPrimaryTenant(tenant);
    return contract;
  }

  private static void assertCode(Throwable thrown, RentalErrorCode code) {
    assertThat(thrown)
        .isInstanceOfSatisfying(
            BusinessException.class, e -> assertThat(e.errorCode()).isEqualTo(code));
  }

  @Test
  void activate_draftContract_occupiesRoomThenActivates() {
    UUID id = UUID.randomUUID();
    UUID roomId = UUID.randomUUID();
    when(contractRepository.findWithTenantById(id))
        .thenReturn(java.util.Optional.of(contract(roomId, ContractStatus.DRAFT)));
    when(contractRepository.transitionStatus(id, ContractStatus.DRAFT, ContractStatus.ACTIVE))
        .thenReturn(1);

    service.activate(id);

    var order = org.mockito.Mockito.inOrder(gateway, contractRepository);
    order.verify(gateway).changeRoomStatus(roomId, "AVAILABLE", "OCCUPIED");
    order.verify(contractRepository)
        .transitionStatus(id, ContractStatus.DRAFT, ContractStatus.ACTIVE);
  }

  @Test
  void activate_notDraft_throwsInvalidStateWithoutCallingProperty() {
    UUID id = UUID.randomUUID();
    when(contractRepository.findWithTenantById(id))
        .thenReturn(java.util.Optional.of(contract(UUID.randomUUID(), ContractStatus.ACTIVE)));

    assertThatThrownBy(() -> service.activate(id))
        .satisfies(t -> assertCode(t, RentalErrorCode.CONTRACT_INVALID_STATE));
    verify(gateway, never()).changeRoomStatus(any(), any(), any());
  }

  @Test
  void activate_roomAlreadyTaken_leavesContractUntouched() {
    UUID id = UUID.randomUUID();
    UUID roomId = UUID.randomUUID();
    when(contractRepository.findWithTenantById(id))
        .thenReturn(java.util.Optional.of(contract(roomId, ContractStatus.DRAFT)));
    doThrow(new BusinessException(RentalErrorCode.ROOM_NOT_AVAILABLE))
        .when(gateway)
        .changeRoomStatus(roomId, "AVAILABLE", "OCCUPIED");

    assertThatThrownBy(() -> service.activate(id))
        .satisfies(t -> assertCode(t, RentalErrorCode.ROOM_NOT_AVAILABLE));
    verify(contractRepository, never()).transitionStatus(any(), any(), any());
  }

  @Test
  void activate_contractChangedMeanwhile_releasesTheRoom() {
    UUID id = UUID.randomUUID();
    UUID roomId = UUID.randomUUID();
    when(contractRepository.findWithTenantById(id))
        .thenReturn(java.util.Optional.of(contract(roomId, ContractStatus.DRAFT)));
    when(contractRepository.transitionStatus(id, ContractStatus.DRAFT, ContractStatus.ACTIVE))
        .thenReturn(0);

    assertThatThrownBy(() -> service.activate(id))
        .satisfies(t -> assertCode(t, RentalErrorCode.CONTRACT_INVALID_STATE));
    verify(gateway).changeRoomStatus(roomId, "OCCUPIED", "AVAILABLE");
  }

  @Test
  void terminate_roomCannotBeFreed_putsContractBackToActive() {
    UUID id = UUID.randomUUID();
    UUID roomId = UUID.randomUUID();
    when(contractRepository.findWithTenantById(id))
        .thenReturn(java.util.Optional.of(contract(roomId, ContractStatus.ACTIVE)));
    when(contractRepository.transitionStatus(id, ContractStatus.ACTIVE, ContractStatus.TERMINATED))
        .thenReturn(1);
    doThrow(new BusinessException(com.bhms.common.error.CommonErrorCode.DOWNSTREAM_UNAVAILABLE))
        .when(gateway)
        .changeRoomStatus(roomId, "OCCUPIED", "AVAILABLE");

    assertThatThrownBy(() -> service.terminate(id)).isInstanceOf(BusinessException.class);
    verify(contractRepository)
        .transitionStatus(id, ContractStatus.TERMINATED, ContractStatus.ACTIVE);
  }
}
