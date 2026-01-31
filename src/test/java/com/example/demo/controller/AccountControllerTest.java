package com.example.demo.controller;

import com.example.demo.TestcontainersConfiguration;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.CreateAccountRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.TransferRequest;
import com.example.demo.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthService authService;

    private String token;

    @BeforeEach
    void setUp() {
        AuthResponse auth = authService.register(new RegisterRequest("accountuser", "account@example.com", "password123"));
        token = auth.getToken();
    }

    @Test
    void createAccount_shouldReturnAccountDetails() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest(new BigDecimal("1000.00"));

        mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").isNotEmpty())
                .andExpect(jsonPath("$.balance").value(1000.00))
                .andExpect(jsonPath("$.ownerUsername").value("accountuser"));
    }

    @Test
    void getMyAccounts_shouldReturnAccounts() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest(new BigDecimal("500.00"));
        mockMvc.perform(post("/api/accounts")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/accounts")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].balance").value(500.00));
    }

    @Test
    void transfer_shouldSucceed() throws Exception {
        // Create two accounts
        CreateAccountRequest req1 = new CreateAccountRequest(new BigDecimal("1000.00"));
        MvcResult result1 = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req1)))
                .andReturn();
        String acc1 = objectMapper.readTree(result1.getResponse().getContentAsString()).get("accountNumber").asText();

        CreateAccountRequest req2 = new CreateAccountRequest(new BigDecimal("500.00"));
        MvcResult result2 = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req2)))
                .andReturn();
        String acc2 = objectMapper.readTree(result2.getResponse().getContentAsString()).get("accountNumber").asText();

        // Transfer
        TransferRequest transfer = new TransferRequest(acc1, acc2, new BigDecimal("200.00"));
        mockMvc.perform(post("/api/accounts/transfer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transfer)))
                .andExpect(status().isOk());

        // Verify balances
        mockMvc.perform(get("/api/accounts/" + acc1)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800.00));

        mockMvc.perform(get("/api/accounts/" + acc2)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(700.00));
    }

    @Test
    void transfer_insufficientFunds_shouldFail() throws Exception {
        CreateAccountRequest req1 = new CreateAccountRequest(new BigDecimal("100.00"));
        MvcResult result1 = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req1)))
                .andReturn();
        String acc1 = objectMapper.readTree(result1.getResponse().getContentAsString()).get("accountNumber").asText();

        CreateAccountRequest req2 = new CreateAccountRequest(new BigDecimal("50.00"));
        MvcResult result2 = mockMvc.perform(post("/api/accounts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req2)))
                .andReturn();
        String acc2 = objectMapper.readTree(result2.getResponse().getContentAsString()).get("accountNumber").asText();

        TransferRequest transfer = new TransferRequest(acc1, acc2, new BigDecimal("500.00"));
        mockMvc.perform(post("/api/accounts/transfer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(transfer)))
                .andExpect(status().isBadRequest());
    }
}
