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
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Import(TestcontainersConfiguration.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullCrudFlow() throws Exception {
        Client client = new Client("Test", "Client",
                "test.client@example.com", LocalDate.of(1991, 5, 20));

        //Create
        String createdJson = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("test.client@example.com"))
                .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(createdJson).get("id").asLong();

        //Read
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Test"));

        //Update
        client.setFirstName("Updated");
        mockMvc.perform(put("/api/clients/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Updated"));

        //Delete
        mockMvc.perform(delete("/api/clients/" + id))
                .andExpect(status().isNoContent());

        //Gone
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllReturnsOk() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getUnknownClientReturns404() throws Exception {
        mockMvc.perform(get("/api/clients/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Client with id 999999 not found"));
    }

    @Test
    void createWithInvalidEmailReturns400() throws Exception {
        Client client = new Client("Bad", "Email", "not-an-email", LocalDate.of(1990, 1, 1));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void clientBecomesGoldWhenPremiumsExceedThreshold() throws Exception {
        Client client = new Client("Gold", "Candidate",
                "gold.candidate@example.com", LocalDate.of(1980, 1, 1));
        String json = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(json).get("id").asLong();

        //A client with no policies is STANDARD
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(jsonPath("$.tier").value("STANDARD"));

        //450 in premiums is still not enough (threshold is 500)
        PolicyRequest small = new PolicyRequest("POL-TIER-0001", PolicyType.AUTO,
                new BigDecimal("450.00"), LocalDate.of(2026, 1, 1),
                LocalDate.of(2026, 12, 31), id);
        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(small)))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(jsonPath("$.tier").value("STANDARD"));

        //Another 100 pushes the total over 500 -> GOLD
        PolicyRequest extra = new PolicyRequest("POL-TIER-0002", PolicyType.TRAVEL,
                new BigDecimal("100.00"), LocalDate.of(2026, 6, 1),
                LocalDate.of(2026, 6, 30), id);
        mockMvc.perform(post("/api/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(extra)))
                .andExpect(status().isCreated());
        mockMvc.perform(get("/api/clients/" + id))
                .andExpect(jsonPath("$.tier").value("GOLD"))
                .andExpect(jsonPath("$.totalPremium").value(550.00));
    }

    @Test
    void createWithFutureDateOfBirthReturns400() throws Exception {
        Client client = new Client("Future", "Born",
                "future.born@example.com", LocalDate.now().plusDays(1));

        mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.dateOfBirth")
                        .value("Date of birth must be in the past"));
    }

    @Test
    void createWithBlankNameReturns400() throws Exception {
        Client client = new Client("", "NoFirstName",
                "no.first@example.com", LocalDate.of(1990, 1, 1));

        String body = mockMvc.perform(post("/api/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(client)))
                .andExpect(status().isBadRequest())
                .andReturn().getResponse().getContentAsString();

        JsonNode fieldErrors = objectMapper.readTree(body).get("fieldErrors");
        org.junit.jupiter.api.Assertions.assertTrue(fieldErrors.has("firstName"));
    }
}
