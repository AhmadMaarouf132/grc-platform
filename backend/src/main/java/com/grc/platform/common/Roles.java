package com.grc.platform.common;

/** Realm roles defined in Keycloak. Keep names in sync with deploy/keycloak/realm-grc.json. */
public final class Roles {
    public static final String ADMIN = "grc-admin";
    public static final String RISK_MANAGER = "risk-manager";
    public static final String AUDITOR = "auditor";
    public static final String USER = "grc-user";

    private Roles() {}
}
