package com.smartstudio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class At01RolePermissionsTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedUserGets401OnProtectedEndpoint() throws Exception {
        mockMvc.perform(get("/api/clients/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "CLIENT")
    void clientCannotAccessStaffOrAdminRoutes() throws Exception {
        mockMvc.perform(get("/api/staff"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "RECEPTIONIST")
    void staffCanSearchClientsButCannotManageAdminAccounts() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminCanAccessAccountManagement() throws Exception {
        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk());
    }
}
