package com.grc.platform.audit;

import com.grc.platform.common.CurrentUserAuditor;
import com.grc.platform.common.TenantContext;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class AuditService {

    private final AuditEventRepository repository;

    public AuditService(AuditEventRepository repository) {
        this.repository = repository;
    }

    /**
     * Appends one event to the chain. Runs inside the caller's transaction so a failed business change
     * leaves no audit row and a failed audit write rolls the change back. Writes are serialised in this
     * process; the primary key on seq rejects a concurrent duplicate from a second node.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public synchronized AuditEvent record(String eventType, String objectType, String objectId,
                                          String outcome, String details) {
        AuditEvent last = repository.findTopByOrderBySeqDesc().orElse(null);
        long seq = last == null ? 1 : last.getSeq() + 1;
        String prev = last == null ? AuditHasher.GENESIS : last.getHash();
        AuditEvent event = new AuditEvent(seq, TenantContext.current(), Instant.now().truncatedTo(ChronoUnit.MILLIS),
                CurrentUserAuditor.currentUsername(), sourceIp(), eventType, objectType, objectId, outcome,
                truncate(details), prev);
        return repository.saveAndFlush(event);
    }

    /** Recomputes every hash. Returns the first broken sequence number, or null if the chain is intact. */
    @Transactional(readOnly = true)
    public Long verifyChain() {
        List<AuditEvent> all = repository.findAll(Sort.by("seq"));
        String prev = AuditHasher.GENESIS;
        long expectedSeq = 1;
        for (AuditEvent e : all) {
            if (e.getSeq() != expectedSeq || !e.getPrevHash().equals(prev) || !AuditHasher.hash(e).equals(e.getHash())) {
                return expectedSeq;
            }
            prev = e.getHash();
            expectedSeq++;
        }
        return null;
    }

    private static String sourceIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
            return attrs.getRequest().getRemoteAddr();
        }
        return null;
    }

    private static String truncate(String s) {
        return s == null || s.length() <= 4000 ? s : s.substring(0, 4000);
    }
}
