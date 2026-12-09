package com.grc.platform.common;

import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
class TenantConfig {

    TenantConfig(@Value("${grc.tenant-id:00000000-0000-0000-0000-000000000001}") UUID tenantId) {
        TenantContext.configure(tenantId);
    }
}
