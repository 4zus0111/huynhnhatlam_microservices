package com.bhms.rental.contract;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ContractRepository
    extends JpaRepository<Contract, UUID>, JpaSpecificationExecutor<Contract> {

  /** Loads the primary tenant too, so the result can be mapped outside a transaction. */
  @EntityGraph(attributePaths = "primaryTenant")
  Optional<Contract> findWithTenantById(UUID id);

  boolean existsByPrimaryTenantIdAndStatusIn(UUID tenantId, Collection<ContractStatus> statuses);

  /** True when another contract of the room in one of {@code statuses} overlaps the range. */
  @Query(
      """
      select count(c) > 0 from Contract c
      where c.roomId = :roomId and c.status in :statuses
        and c.startDate <= :endDate and c.endDate >= :startDate
      """)
  boolean existsOverlap(
      @Param("roomId") UUID roomId,
      @Param("statuses") Collection<ContractStatus> statuses,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate);

  @Query(
      """
      select count(c) > 0 from Contract c
      where c.roomId = :roomId and c.status in :statuses and c.id <> :excludeId
        and c.startDate <= :endDate and c.endDate >= :startDate
      """)
  boolean existsOverlapExcluding(
      @Param("roomId") UUID roomId,
      @Param("statuses") Collection<ContractStatus> statuses,
      @Param("startDate") LocalDate startDate,
      @Param("endDate") LocalDate endDate,
      @Param("excludeId") UUID excludeId);

  @Query(value = "SELECT nextval('contract_no_seq')", nativeQuery = true)
  long nextContractSequence();
}
