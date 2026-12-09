package com.grc.platform;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.grc.platform.audit.AuditEventRepository;
import com.grc.platform.audit.AuditService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BusinessUnitApiTest {

    @Autowired MockMvc mvc;
    @Autowired AuditEventRepository auditEvents;
    @Autowired AuditService auditService;

    static RequestPostProcessor admin() {
        return jwt().jwt(j -> j.subject("admin1").claim("preferred_username", "admin1"))
                .authorities(new SimpleGrantedAuthority("ROLE_grc-admin"));
    }

    static RequestPostProcessor plainUser() {
        return jwt().jwt(j -> j.subject("user1").claim("preferred_username", "user1"))
                .authorities(new SimpleGrantedAuthority("ROLE_grc-user"));
    }

    static String body(String code, String parentId) {
        return """
            {"code":"%s","nameAr":"الإدارة المالية","nameEn":"Finance","defenceLine":"FIRST","parentId":%s}
            """.formatted(code, parentId == null ? "null" : "\"" + parentId + "\"");
    }

    @Test
    void rejectsAnonymousRequests() throws Exception {
        mvc.perform(get("/api/v1/business-units")).andExpect(status().isUnauthorized());
    }

    @Test
    void onlyAdminsCanCreate() throws Exception {
        mvc.perform(post("/api/v1/business-units").with(plainUser())
                .contentType(MediaType.APPLICATION_JSON).content(body("FIN-X", null)))
            .andExpect(status().isForbidden());
    }

    @Test
    void createUpdateDeleteAreAuditedAndChainStaysIntact() throws Exception {
        long before = auditEvents.count();

        String created = mvc.perform(post("/api/v1/business-units").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content(body("FIN", null)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nameAr").value("الإدارة المالية"))
            .andReturn().getResponse().getContentAsString();
        String id = created.replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(put("/api/v1/business-units/" + id).with(admin())
                .contentType(MediaType.APPLICATION_JSON).content(body("FIN2", null)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value("FIN2"));

        mvc.perform(delete("/api/v1/business-units/" + id).with(admin()))
            .andExpect(status().isNoContent());
        mvc.perform(get("/api/v1/business-units/" + id).with(admin()))
            .andExpect(status().isNotFound());

        assertThat(auditEvents.count()).isEqualTo(before + 3);
        assertThat(auditService.verifyChain()).isNull();
        assertThat(auditEvents.findTopByOrderBySeqDesc().orElseThrow().getUsername()).isEqualTo("admin1");
    }

    @Test
    void rejectsDuplicateCodeAndCycles() throws Exception {
        String parent = mvc.perform(post("/api/v1/business-units").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content(body("OPS", null)))
            .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString()
            .replaceAll(".*\"id\":\"([^\"]+)\".*", "$1");

        mvc.perform(post("/api/v1/business-units").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content(body("OPS", null)))
            .andExpect(status().isConflict());

        mvc.perform(put("/api/v1/business-units/" + parent).with(admin())
                .contentType(MediaType.APPLICATION_JSON).content(body("OPS", parent)))
            .andExpect(status().isBadRequest());
    }

    @Test
    void auditTrailIsRestrictedToAdminsAndAuditors() throws Exception {
        mvc.perform(get("/api/v1/audit-events").with(plainUser())).andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/audit-events/verify").with(admin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.intact").value(true));
    }
}
