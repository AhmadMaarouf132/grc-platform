package com.grc.platform.org;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BusinessUnitRepository extends JpaRepository<BusinessUnit, UUID> {

    List<BusinessUnit> findByTenantIdAndDeletedAtIsNullOrderByCode(UUID tenantId);

    Optional<BusinessUnit> findByIdAndTenantIdAndDeletedAtIsNull(UUID id, UUID tenantId);

    boolean existsByTenantIdAndCodeAndDeletedAtIsNull(UUID tenantId, String code);
}
