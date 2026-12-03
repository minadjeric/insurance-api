package com.minadjeric.insurance.controller;

import com.minadjeric.insurance.TestcontainersConfiguration;
import com.minadjeric.insurance.dto.PolicyRequest;
import com.minadjeric.insurance.model.Client;
import com.minadjeric.insurance.model.PolicyType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestcontainersConfiguration.class)
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long createClient(String email) throws Exception {
        Client client = new Client("Policy", "Owner", email, LocalDate.of(1988, 2, 14));
        String json = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(json).get("id").asLong();
    }

    @Test
    void createPolicyForClient() throws Exception {
        long clientId = createClient("policy.owner@example.com");

        PolicyRequest request = new PolicyRequest("POL-TEST-0001", PolicyType.AUTO,
                new BigDecimal("300.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), clientId);

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.policyNumber").value("POL-TEST-0001"))
                .andExpect(jsonPath("$.client.id").value(clientId));

        //The policy is listed under the client
        mockMvc.perform(get("/api/clients/" + clientId + "/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyNumber").value("POL-TEST-0001"));
    }

    @Test
    void createPolicyForUnknownClientReturns404() throws Exception {
        PolicyRequest request = new PolicyRequest("POL-TEST-0002", PolicyType.LIFE,
                new BigDecimal("55.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), 999999L);

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void createPolicyWithNegativePremiumReturns400() throws Exception {
        long clientId = createClient("negative.premium@example.com");

        PolicyRequest request = new PolicyRequest("POL-TEST-0003", PolicyType.HEALTH,
                new BigDecimal("-10.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), clientId);

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.premium").exists());
    }

    @Test
    void deletingClientWithPoliciesReturns409() throws Exception {
        long clientId = createClient("has.policies@example.com");

        PolicyRequest request = new PolicyRequest("POL-TEST-0004", PolicyType.PROPERTY,
                new BigDecimal("800.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), clientId);

        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/clients/" + clientId))
                .andExpect(status().isConflict());
    }
}
