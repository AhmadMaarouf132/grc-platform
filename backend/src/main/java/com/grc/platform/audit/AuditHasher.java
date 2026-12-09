package com.grc.platform.audit;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

final class AuditHasher {

    static final String GENESIS = "0".repeat(64);

    private AuditHasher() {}

    static String hash(AuditEvent e) {
        String canonical = String.join("\u001f",
                String.valueOf(e.getSeq()),
                String.valueOf(e.getTenantId()),
                String.valueOf(e.getOccurredAt().toEpochMilli()),
                e.getUsername(),
                Objects.toString(e.getSourceIp(), ""),
                e.getEventType(),
                Objects.toString(e.getObjectType(), ""),
                Objects.toString(e.getObjectId(), ""),
                e.getOutcome(),
                Objects.toString(e.getDetails(), ""),
                e.getPrevHash());
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(canonical.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
