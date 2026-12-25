package com.securedevops.controller;

import com.securedevops.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void testRegisterPageDisplaysRoleBasedInformationForAdminAndAuditor() throws Exception {
        mockMvc.perform(get("/register"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Administrator (Full Administrative Control)")))
                .andExpect(content().string(containsString("Auditor (Read-Only Compliance &amp; Governance)")))
                .andExpect(content().string(containsString("ROLE_ADMIN")))
                .andExpect(content().string(containsString("ROLE_AUDITOR")))
                .andExpect(content().string(containsString("Granted Capabilities:")));
    }

    @Test
    void testRegisterAdministratorAccountRedirectsWithAdminRoleInformation() throws Exception {
        MvcResult result = mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Alice Admin")
                        .param("email", "alice.admin@example.com")
                        .param("username", "aliceadmin")
                        .param("password", "secret123")
                        .param("role", "ROLE_ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("registeredUsername", "aliceadmin"))
                .andExpect(flash().attribute("registeredRole", Role.ROLE_ADMIN))
                .andReturn();

        mockMvc.perform(get("/login").flashAttrs(result.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Administrator (ROLE_ADMIN)")))
                .andExpect(content().string(containsString("Full Administrative Control")))
                .andExpect(content().string(containsString("Configure tool integrations, API credentials, and system settings")));
    }

    @Test
    void testRegisterAuditorAccountRedirectsWithAuditorRoleInformation() throws Exception {
        MvcResult result = mockMvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Bob Auditor")
                        .param("email", "bob.auditor@example.com")
                        .param("username", "bobauditor")
                        .param("password", "secret123")
                        .param("role", "ROLE_AUDITOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"))
                .andExpect(flash().attribute("registeredUsername", "bobauditor"))
                .andExpect(flash().attribute("registeredRole", Role.ROLE_AUDITOR))
                .andReturn();

        mockMvc.perform(get("/login").flashAttrs(result.getFlashMap()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Auditor (ROLE_AUDITOR)")))
                .andExpect(content().string(containsString("Read-Only Compliance &amp; Governance")))
                .andExpect(content().string(containsString("Read-only restriction: cannot create/edit/archive projects")));
    }

    @Test
    @WithMockUser(username = "auditor1", roles = {"AUDITOR"})
    void testAuditorHasReadAccessAndIsBlockedFromMutatingOrSettingsEndpoints() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auditor/dashboard"));
        mockMvc.perform(get("/auditor/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Auditor Compliance & Governance Dashboard")))
                .andExpect(content().string(containsString("Compliance Matrix")))
                .andExpect(content().string(containsString("Immutable Audit Trail")));
        mockMvc.perform(get("/auditor/compliance"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Organization Compliance & Risk Matrix")));
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());

        mockMvc.perform(get("/projects")).andExpect(status().isOk());
        mockMvc.perform(get("/findings")).andExpect(status().isOk());
        mockMvc.perform(get("/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/audit-logs")).andExpect(status().isOk());

        mockMvc.perform(get("/projects/new")).andExpect(status().isForbidden());
        mockMvc.perform(get("/settings")).andExpect(status().isForbidden());
        mockMvc.perform(post("/projects").with(csrf())).andExpect(status().isForbidden());
        mockMvc.perform(post("/findings/f-8001/resolve").with(csrf())).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin1", roles = {"ADMIN"})
    void testAdminCanAccessSettingsAndProjectCreation() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
        mockMvc.perform(get("/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Administrator Control Plane")))
                .andExpect(content().string(containsString("User & RBAC Directory")))
                .andExpect(content().string(containsString("Tool Integrations")));
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("User & Role-Based Access Control (RBAC)")));
        mockMvc.perform(get("/auditor/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/auditor/compliance")).andExpect(status().isForbidden());

        mockMvc.perform(get("/projects/new")).andExpect(status().isOk());
        mockMvc.perform(get("/settings"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("ROLE_AUDITOR (Auditor)")));
    }

    @Test
    @WithMockUser(username = "dev1", roles = {"DEVELOPER"})
    void testDeveloperDashboardAndIsolationFromAdminAndAuditorDashboards() throws Exception {
        mockMvc.perform(get("/dashboard"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Developer Security Dashboard")))
                .andExpect(content().string(containsString("Engineering Workspace")))
                .andExpect(content().string(containsString("Security Reports")))
                .andExpect(content().string(containsString("Audit Logs")))
                .andExpect(content().string(containsString("Integrations & Settings")));
        mockMvc.perform(get("/reports")).andExpect(status().isOk());
        mockMvc.perform(get("/audit-logs")).andExpect(status().isOk());
        mockMvc.perform(get("/settings")).andExpect(status().isOk());
        mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/admin/users")).andExpect(status().isForbidden());
        mockMvc.perform(get("/auditor/dashboard")).andExpect(status().isForbidden());
        mockMvc.perform(get("/auditor/compliance")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "freshadmin", roles = {"ADMIN"})
    void testNewUserStartsWithZeroProjectsAndRetainsCreatedProjects() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProjects").value(0))
                .andExpect(jsonPath("$.totalVulnerabilities").value(0));

        mockMvc.perform(post("/projects")
                        .with(csrf())
                        .param("name", "Fresh Admin Service")
                        .param("description", "Created by freshadmin")
                        .param("technology", "Java")
                        .param("defaultBranch", "main"))
                .andExpect(status().is3xxRedirection());

        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProjects").value(1));

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Fresh Admin Service")));
    }

    @Test
    @WithMockUser(username = "anotherfreshdev", roles = {"DEVELOPER"})
    void testSecondNewUserAlsoStartsWithZeroProjects() throws Exception {
        mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProjects").value(0));
    }

    @Test
    void testRegisteredUsersCanLoginAnytimeByUsernameOrEmailAccordingToRole() throws Exception {
        // 1. Register one account for each role
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Tanuja Dev")
                        .param("email", "tanuja.dev@example.com")
                        .param("username", "tanuja_dev")
                        .param("password", "pass1234")
                        .param("role", "ROLE_DEVELOPER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Tanuja Admin")
                        .param("email", "tanuja.admin@example.com")
                        .param("username", "tanuja_admin")
                        .param("password", "pass1234")
                        .param("role", "ROLE_ADMIN"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Tanuja Auditor")
                        .param("email", "tanuja.auditor@example.com")
                        .param("username", "tanuja_auditor")
                        .param("password", "pass1234")
                        .param("role", "ROLE_AUDITOR"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        // Case-variant duplicate username must be rejected so login never hits ambiguous matches
        mockMvc.perform(post("/register").with(csrf())
                        .param("fullName", "Duplicate Case")
                        .param("email", "dup.dev@example.com")
                        .param("username", "Tanuja_Dev")
                        .param("password", "pass1234")
                        .param("role", "ROLE_DEVELOPER"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/register"));

        // 2. Login page displays role selector options
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Select Role to Sign In")))
                .andExpect(content().string(containsString("name=\"loginRole\"")))
                .andExpect(content().string(containsString("value=\"ROLE_DEVELOPER\"")))
                .andExpect(content().string(containsString("value=\"ROLE_ADMIN\"")))
                .andExpect(content().string(containsString("value=\"ROLE_AUDITOR\"")));

        // 3. Developer selecting wrong role (ROLE_ADMIN or ROLE_AUDITOR) is rejected with roleError
        MvcResult mismatchResult = mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_ADMIN")
                        .param("username", "tanuja_dev")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?roleError=true"))
                .andReturn();
        mockMvc.perform(get("/login").param("roleError", "true")
                        .session((MockHttpSession) mismatchResult.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Role mismatch: this account is registered as Developer (ROLE_DEVELOPER)")));

        // Wrong password with mismatched role must NOT reveal the account's registered role
        mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_ADMIN")
                        .param("username", "tanuja_dev")
                        .param("password", "wrongpass"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error=true"));

        // 4. Developer logs in with matching role (mixed-case username and email) -> /dashboard
        MvcResult devLogin = mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_DEVELOPER")
                        .param("username", "Tanuja_Dev")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        mockMvc.perform(get("/dashboard").session((MockHttpSession) devLogin.getRequest().getSession(false)))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Developer Security Dashboard")));

        MvcResult devEmailLogin = mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_DEVELOPER")
                        .param("username", "tanuja.dev@example.com")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        mockMvc.perform(get("/settings").session((MockHttpSession) devEmailLogin.getRequest().getSession(false)))
                .andExpect(status().isOk());

        // 5. Admin logs in with matching role -> /dashboard redirects to /admin/dashboard
        MvcResult adminLogin = mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_ADMIN")
                        .param("username", "tanuja_admin")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        MockHttpSession adminSession = (MockHttpSession) adminLogin.getRequest().getSession(false);
        mockMvc.perform(get("/dashboard").session(adminSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
        mockMvc.perform(get("/admin/dashboard").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Administrator Control Plane")));

        // 6. Auditor logs in by email with matching role -> /dashboard redirects to /auditor/dashboard
        MvcResult auditorLogin = mockMvc.perform(post("/login").with(csrf())
                        .param("loginRole", "ROLE_AUDITOR")
                        .param("username", "tanuja.auditor@example.com")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andReturn();
        MockHttpSession auditorSession = (MockHttpSession) auditorLogin.getRequest().getSession(false);
        mockMvc.perform(get("/dashboard").session(auditorSession))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auditor/dashboard"));
        mockMvc.perform(get("/auditor/dashboard").session(auditorSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Auditor Compliance & Governance Dashboard")));
    }
}
