package com.grc.platform.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * One row per security-relevant event. Rows are only ever inserted. Each row stores the hash of the
 * previous row, so editing or deleting any row breaks the chain and {@link AuditService#verifyChain()} reports it.
 */
@Entity
@Table(name = "audit_event")
public class AuditEvent {

    @Id
    private Long seq;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Column(name = "source_ip", length = 64)
    private String sourceIp;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @Column(name = "object_type", length = 60)
    private String objectType;

    @Column(name = "object_id", length = 64)
    private String objectId;

    @Column(name = "outcome", nullable = false, length = 20)
    private String outcome;

    @Column(name = "details", length = 4000)
    private String details;

    @Column(name = "prev_hash", nullable = false, length = 64)
    private String prevHash;

    @Column(name = "hash", nullable = false, length = 64)
    private String hash;

    protected AuditEvent() {}

    AuditEvent(long seq, UUID tenantId, Instant occurredAt, String username, String sourceIp, String eventType,
               String objectType, String objectId, String outcome, String details, String prevHash) {
        this.seq = seq;
        this.tenantId = tenantId;
        this.occurredAt = occurredAt;
        this.username = username;
        this.sourceIp = sourceIp;
        this.eventType = eventType;
        this.objectType = objectType;
        this.objectId = objectId;
        this.outcome = outcome;
        this.details = details;
        this.prevHash = prevHash;
        this.hash = AuditHasher.hash(this);
    }

    public Long getSeq() { return seq; }
    public UUID getTenantId() { return tenantId; }
    public Instant getOccurredAt() { return occurredAt; }
    public String getUsername() { return username; }
    public String getSourceIp() { return sourceIp; }
    public String getEventType() { return eventType; }
    public String getObjectType() { return objectType; }
    public String getObjectId() { return objectId; }
    public String getOutcome() { return outcome; }
    public String getDetails() { return details; }
    public String getPrevHash() { return prevHash; }
    public String getHash() { return hash; }
}
