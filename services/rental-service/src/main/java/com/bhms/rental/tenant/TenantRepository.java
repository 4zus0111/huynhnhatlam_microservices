package com.bhms.rental.tenant;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface TenantRepository
    extends JpaRepository<Tenant, UUID>, JpaSpecificationExecutor<Tenant> {

  boolean existsByIdNumber(String idNumber);

  boolean existsByIdNumberAndIdNot(String idNumber, UUID id);
}
