package com.grc.platform.org;

import com.grc.platform.audit.AuditService;
import com.grc.platform.common.NotFoundException;
import com.grc.platform.common.TenantContext;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BusinessUnitService {

    private static final String TYPE = "business_unit";

    private final BusinessUnitRepository repository;
    private final AuditService audit;

    BusinessUnitService(BusinessUnitRepository repository, AuditService audit) {
        this.repository = repository;
        this.audit = audit;
    }

    @Transactional(readOnly = true)
    public List<BusinessUnit> list() {
        return repository.findByTenantIdAndDeletedAtIsNullOrderByCode(TenantContext.current());
    }

    @Transactional(readOnly = true)
    public BusinessUnit get(UUID id) {
        return repository.findByIdAndTenantIdAndDeletedAtIsNull(id, TenantContext.current())
                .orElseThrow(() -> new NotFoundException("Business unit"));
    }

    @Transactional
    public BusinessUnit create(BusinessUnitDto.Request r) {
        if (repository.existsByTenantIdAndCodeAndDeletedAtIsNull(TenantContext.current(), r.code())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Code already in use");
        }
        checkParent(null, r.parentId());
        BusinessUnit unit = repository.save(
                new BusinessUnit(r.parentId(), r.code(), r.nameAr(), r.nameEn(), r.defenceLine()));
        audit.record("CREATE", TYPE, unit.getId().toString(), "SUCCESS", describe(unit));
        return unit;
    }

    @Transactional
    public BusinessUnit update(UUID id, BusinessUnitDto.Request r) {
        BusinessUnit unit = get(id);
        String before = describe(unit);
        checkParent(id, r.parentId());
        unit.update(r.parentId(), r.code(), r.nameAr(), r.nameEn(), r.defenceLine());
        repository.flush();
        audit.record("UPDATE", TYPE, id.toString(), "SUCCESS", "before=" + before + " after=" + describe(unit));
        return unit;
    }

    @Transactional
    public void delete(UUID id) {
        BusinessUnit unit = get(id);
        unit.markDeleted();
        audit.record("DELETE", TYPE, id.toString(), "SUCCESS", describe(unit));
    }

    /** Rejects a missing parent and any parent that would create a cycle in the tree. */
    private void checkParent(UUID self, UUID parentId) {
        UUID cursor = parentId;
        while (cursor != null) {
            if (cursor.equals(self)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A unit cannot be its own ancestor");
            }
            cursor = get(cursor).getParentId();
        }
    }

    private static String describe(BusinessUnit u) {
        return "{code=" + u.getCode() + ", nameEn=" + u.getNameEn() + ", nameAr=" + u.getNameAr()
                + ", parentId=" + u.getParentId() + ", defenceLine=" + u.getDefenceLine() + "}";
    }
}
