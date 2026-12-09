package com.grc.platform.audit;

import com.grc.platform.common.Roles;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/audit-events")
@PreAuthorize("hasAnyRole('" + Roles.ADMIN + "','" + Roles.AUDITOR + "')")
public class AuditController {

    private final AuditEventRepository repository;
    private final AuditService auditService;

    AuditController(AuditEventRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    /** Reading the audit trail is itself audited, as the RFP requires. */
    @GetMapping
    @Transactional
    public Page<AuditEvent> list(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "50") int size) {
        auditService.record("AUDIT_LOG_READ", "audit_event", null, "SUCCESS", "page=" + page);
        return repository.findAll(PageRequest.of(page, Math.min(size, 500), Sort.by(Sort.Direction.DESC, "seq")));
    }

    @GetMapping("/verify")
    @Transactional
    public Map<String, Object> verify() {
        Long broken = auditService.verifyChain();
        auditService.record("AUDIT_LOG_VERIFY", "audit_event", null, broken == null ? "SUCCESS" : "FAILURE", null);
        return broken == null ? Map.of("intact", true) : Map.of("intact", false, "firstBrokenSeq", broken);
    }
}
