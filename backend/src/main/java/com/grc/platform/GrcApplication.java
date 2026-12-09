package com.grc.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing(auditorAwareRef = "currentUserAuditor")
public class GrcApplication {

    public static void main(String[] args) {
        disableOutboundTelemetry();
        SpringApplication.run(GrcApplication.class, args);
    }

    /**
     * The platform must make no outbound calls the client has not approved (RFP section س.1).
     * Liquibase sends usage analytics by default; switch that off before anything loads it.
     */
    static void disableOutboundTelemetry() {
        System.setProperty("liquibase.analytics.enabled", "false");
    }
}
