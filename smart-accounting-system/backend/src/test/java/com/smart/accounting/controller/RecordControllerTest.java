package com.smart.accounting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.accounting.dto.CategoryRequest;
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
class RecordControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;
    private Long categoryId;

    @BeforeEach
    void setUp() throws Exception {
        // Register and get token
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("recordtest" + System.currentTimeMillis());
        registerRequest.setPassword("123456");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        token = objectMapper.readTree(response).get("data").get("token").asText();

        // Get first category ID (default categories are created on registration)
        MvcResult catResult = mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();

        String catResponse = catResult.getResponse().getContentAsString();
        categoryId = objectMapper.readTree(catResponse).get("data").get(0).get("id").asLong();
    }

    @Test
    void testGetRecords() throws Exception {
        mockMvc.perform(get("/api/records")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray());
    }

    @Test
    void testGetRecordsWithPagination() throws Exception {
        mockMvc.perform(get("/api/records")
                .param("current", "1")
                .param("size", "5")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.current").value(1))
                .andExpect(jsonPath("$.data.size").value(5));
    }

    @Test
    void testCreateRecord() throws Exception {
        RecordRequest request = new RecordRequest();
        request.setCategoryId(categoryId);
        request.setAmount(new BigDecimal("100.50"));
        request.setType(1);
        request.setRemark("Test income");
        request.setRecordDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.amount").value(100.50));
    }

    @Test
    void testUpdateRecord() throws Exception {
        // First create a record
        RecordRequest createRequest = new RecordRequest();
        createRequest.setCategoryId(categoryId);
        createRequest.setAmount(new BigDecimal("50.00"));
        createRequest.setType(1);
        createRequest.setRemark("Original");
        createRequest.setRecordDate(LocalDate.now());

        MvcResult createResult = mockMvc.perform(post("/api/records")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Long recordId = objectMapper.readTree(response).get("data").get("id").asLong();

        // Update the record
        RecordRequest updateRequest = new RecordRequest();
        updateRequest.setCategoryId(categoryId);
        updateRequest.setAmount(new BigDecimal("75.00"));
        updateRequest.setType(1);
        updateRequest.setRemark("Updated");
        updateRequest.setRecordDate(LocalDate.now());

        mockMvc.perform(put("/api/records/" + recordId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.amount").value(75.00))
                .andExpect(jsonPath("$.data.remark").value("Updated"));
    }

    @Test
    void testDeleteRecord() throws Exception {
        // First create a record
        RecordRequest createRequest = new RecordRequest();
        createRequest.setCategoryId(categoryId);
        createRequest.setAmount(new BigDecimal("25.00"));
        createRequest.setType(2);
        createRequest.setRemark("To Delete");
        createRequest.setRecordDate(LocalDate.now());

        MvcResult createResult = mockMvc.perform(post("/api/records")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Long recordId = objectMapper.readTree(response).get("data").get("id").asLong();

        // Delete the record
        mockMvc.perform(delete("/api/records/" + recordId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testGetRecordsWithFilter() throws Exception {
        // Create a record first
        RecordRequest request = new RecordRequest();
        request.setCategoryId(categoryId);
        request.setAmount(new BigDecimal("200.00"));
        request.setType(2);
        request.setRemark("Filter test");
        request.setRecordDate(LocalDate.now());

        mockMvc.perform(post("/api/records")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        // Filter by type
        mockMvc.perform(get("/api/records")
                .param("type", "2")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
