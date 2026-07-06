package com.sebag.itsm.interfaces.rest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
                                  "category": "Access",
                                  "priority": "HIGH"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(org.hamcrest.Matchers.startsWith("INC-")))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.clientUsername").value("client"));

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
                                  "category": "Software",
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
