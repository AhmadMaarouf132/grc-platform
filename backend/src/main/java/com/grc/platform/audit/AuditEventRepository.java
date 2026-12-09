package com.grc.platform.audit;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditEventRepository extends JpaRepository<AuditEvent, Long> {

    Optional<AuditEvent> findTopByOrderBySeqDesc();

    Page<AuditEvent> findByObjectTypeAndObjectIdOrderBySeqDesc(String objectType, String objectId, Pageable page);
}
