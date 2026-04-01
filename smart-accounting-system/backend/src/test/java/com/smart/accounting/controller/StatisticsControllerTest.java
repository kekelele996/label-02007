package com.smart.accounting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.accounting.dto.RecordRequest;
import com.smart.accounting.dto.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StatisticsControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;
    private Long incomeCategoryId;
    private Long expenseCategoryId;

    @BeforeEach
    void setUp() throws Exception {
        // Register and get token
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("statstest" + System.currentTimeMillis());
        registerRequest.setPassword("123456");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        token = objectMapper.readTree(response).get("data").get("token").asText();

        // Get category IDs
        MvcResult catResult = mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String catResponse = catResult.getResponse().getContentAsString();
        var categories = objectMapper.readTree(catResponse).get("data");
        for (var cat : categories) {
            if (cat.get("type").asInt() == 1 && incomeCategoryId == null) {
                incomeCategoryId = cat.get("id").asLong();
            } else if (cat.get("type").asInt() == 2 && expenseCategoryId == null) {
                expenseCategoryId = cat.get("id").asLong();
            }
        }

        // Create some test records
        createRecord(incomeCategoryId, new BigDecimal("1000.00"), 1, "Income 1");
        createRecord(incomeCategoryId, new BigDecimal("500.00"), 1, "Income 2");
        createRecord(expenseCategoryId, new BigDecimal("200.00"), 2, "Expense 1");
        createRecord(expenseCategoryId, new BigDecimal("100.00"), 2, "Expense 2");
    }

    private void createRecord(Long categoryId, BigDecimal amount, int type, String remark) throws Exception {
        RecordRequest request = new RecordRequest();
        request.setCategoryId(categoryId);
        request.setAmount(amount);
        request.setType(type);
        request.setRemark(remark);
        request.setRecordDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());
    }

    @Test
    void testGetSummary() throws Exception {
        mockMvc.perform(get("/api/statistics/summary")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalIncome").exists())
                .andExpect(jsonPath("$.data.totalExpense").exists())
                .andExpect(jsonPath("$.data.balance").exists());
    }

    @Test
    void testGetSummaryWithDateRange() throws Exception {
        String startDate = LocalDate.now().minusDays(7).toString();
        String endDate = LocalDate.now().toString();

        mockMvc.perform(get("/api/statistics/summary")
                .param("startDate", startDate)
                .param("endDate", endDate)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.totalIncome").value(1500.00))
                .andExpect(jsonPath("$.data.totalExpense").value(300.00))
                .andExpect(jsonPath("$.data.balance").value(1200.00));
    }

    @Test
    void testGetCategoryStatistics() throws Exception {
        mockMvc.perform(get("/api/statistics/category")
                .param("type", "1")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetExpenseCategoryStatistics() throws Exception {
        mockMvc.perform(get("/api/statistics/category")
                .param("type", "2")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetTrendStatistics() throws Exception {
        String startDate = LocalDate.now().minusDays(30).toString();
        String endDate = LocalDate.now().toString();

        mockMvc.perform(get("/api/statistics/trend")
                .param("startDate", startDate)
                .param("endDate", endDate)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetTrendStatisticsWithoutDateRange() throws Exception {
        mockMvc.perform(get("/api/statistics/trend")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
