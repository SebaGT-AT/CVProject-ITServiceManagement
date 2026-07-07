package com.sebag.itsm.interfaces.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sebag.itsm.domain.auth.Role;
import com.sebag.itsm.domain.auth.RoleName;
import com.sebag.itsm.domain.auth.UserAccount;
import com.sebag.itsm.infrastructure.persistence.RoleRepository;
import com.sebag.itsm.infrastructure.persistence.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUpSecondaryClient() {
        if (userAccountRepository.findByUsername("client2").isPresent()) {
            return;
        }

        Role clientRole = roleRepository.findByName(RoleName.ROLE_CLIENT)
                .orElseThrow();

        UserAccount secondaryClient = new UserAccount(
                "Client Two",
                "client2@itsm.local",
                "client2",
                passwordEncoder.encode("Client123!"),
                true
        );
        secondaryClient.assignRole(clientRole);
        userAccountRepository.save(secondaryClient);
    }

    @Test
    void clientShouldCreateAndListOwnTickets() throws Exception {
        String token = loginAndExtractToken("client", "Client123!");

        mockMvc.perform(post("/api/v1/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "VPN access issue",
                                  "description": "I cannot connect to the corporate VPN from home.",
                                  "categoryName": "Access",
                                  "priority": "HIGH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.startsWith("INC-")))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.clientUsername").value("client"))
                .andExpect(jsonPath("$.categoryName").value("Access"))
                .andExpect(jsonPath("$.resolutionTargetHours").value(8));

        mockMvc.perform(get("/api/v1/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].clientUsername").value("client"));
    }

    @Test
    void clientShouldNotAccessAnotherClientsTicket() throws Exception {
        String clientOneToken = loginAndExtractToken("client", "Client123!");
        String clientTwoToken = loginAndExtractToken("client2", "Client123!");

        MvcResult creation = mockMvc.perform(post("/api/v1/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clientOneToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Email outage",
                                  "description": "Inbox is not syncing with Outlook.",
                                  "categoryName": "Software",
                                  "priority": "MEDIUM"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String body = creation.getResponse().getContentAsString();
        String ticketId = body.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/v1/tickets/" + ticketId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(clientTwoToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have access to this ticket"));
    }

    @Test
    void adminShouldAssignTicketAndAgentShouldAdvanceWorkflow() throws Exception {
        String clientToken = loginAndExtractToken("client", "Client123!");
        String adminToken = loginAndExtractToken("admin", "Admin123!");
        String agentToken = loginAndExtractToken("agent", "Agent123!");

        MvcResult creation = mockMvc.perform(post("/api/v1/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Switch replacement",
                                  "description": "Floor switch is dropping packets intermittently.",
                                  "categoryName": "Networks",
                                  "priority": "CRITICAL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String ticketId = creation.getResponse().getContentAsString().replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(patch("/api/v1/tickets/" + ticketId + "/assignment")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "agentUsername": "agent"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ASSIGNED"))
                .andExpect(jsonPath("$.assignedAgentUsername").value("agent"));

        mockMvc.perform(patch("/api/v1/tickets/" + ticketId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(agentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "IN_PROGRESS"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));

        mockMvc.perform(patch("/api/v1/tickets/" + ticketId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(agentToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "RESOLVED"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESOLVED"))
                .andExpect(jsonPath("$.resolvedAt").isNotEmpty());
    }

    @Test
    void shouldRejectInvalidWorkflowTransition() throws Exception {
        String clientToken = loginAndExtractToken("client", "Client123!");
        String adminToken = loginAndExtractToken("admin", "Admin123!");

        MvcResult creation = mockMvc.perform(post("/api/v1/tickets")
                        .header(HttpHeaders.AUTHORIZATION, bearer(clientToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Laptop setup",
                                  "description": "New starter needs laptop imaging.",
                                  "categoryName": "Hardware",
                                  "priority": "LOW"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();

        String ticketId = creation.getResponse().getContentAsString().replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(patch("/api/v1/tickets/" + ticketId + "/status")
                        .header(HttpHeaders.AUTHORIZATION, bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "status": "RESOLVED"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Transition from NEW to RESOLVED is not allowed"));
    }

    @Test
    void shouldExposeTicketCatalogs() throws Exception {
        String token = loginAndExtractToken("client", "Client123!");

        mockMvc.perform(get("/api/v1/tickets/catalog/categories")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").isNotEmpty());

        mockMvc.perform(get("/api/v1/tickets/catalog/priorities")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].code").isNotEmpty())
                .andExpect(jsonPath("$[0].resolutionTargetHours").isNumber());
    }

    private String loginAndExtractToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        return body.replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
