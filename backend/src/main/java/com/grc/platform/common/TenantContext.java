package com.grc.platform.common;

import java.util.UUID;

/**
 * On-prem installs serve one tenant. The id is fixed per installation; a shared SaaS
 * deployment can later resolve it per request without changing the data model.
 */
public final class TenantContext {

    private static volatile UUID installationTenant =
            UUID.fromString("00000000-0000-0000-0000-000000000001");

    private TenantContext() {}

    public static UUID current() {
        return installationTenant;
    }

    static void configure(UUID tenantId) {
        installationTenant = tenantId;
    }
}
