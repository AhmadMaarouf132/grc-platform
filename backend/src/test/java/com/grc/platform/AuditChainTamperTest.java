package com.grc.platform;

import static org.assertj.core.api.Assertions.assertThat;

import com.grc.platform.audit.AuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:tamper;MODE=PostgreSQL;DB_CLOSE_DELAY=-1")
@ActiveProfiles("test")
@DirtiesContext
class AuditChainTamperTest {

    @Autowired AuditService audit;
    @Autowired TransactionTemplate tx;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void emptyChain() {
        jdbc.update("DELETE FROM audit_event");
    }

    @Test
    void detectsAnEditedRow() {
        tx.executeWithoutResult(s -> {
            audit.record("LOGIN", "user", "u1", "SUCCESS", null);
            audit.record("CREATE", "risk", "r1", "SUCCESS", "first");
            audit.record("CREATE", "risk", "r2", "SUCCESS", "second");
        });
        assertThat(audit.verifyChain()).isNull();

        jdbc.update("UPDATE audit_event SET details = 'changed' WHERE seq = 2");
        assertThat(audit.verifyChain()).isEqualTo(2L);
    }

    @Test
    void detectsADeletedRow() {
        tx.executeWithoutResult(s -> {
            audit.record("A", null, null, "SUCCESS", null);
            audit.record("B", null, null, "SUCCESS", null);
        });
        long last = jdbc.queryForObject("SELECT MAX(seq) FROM audit_event", Long.class);
        jdbc.update("DELETE FROM audit_event WHERE seq = ?", last - 1);
        assertThat(audit.verifyChain()).isNotNull();
    }
}
