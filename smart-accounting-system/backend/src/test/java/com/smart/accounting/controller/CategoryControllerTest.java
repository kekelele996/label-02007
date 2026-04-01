package com.smart.accounting.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smart.accounting.dto.CategoryRequest;
import com.smart.accounting.dto.RegisterRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CategoryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        // Register and get token
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("cattest" + System.currentTimeMillis());
        registerRequest.setPassword("123456");

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = result.getResponse().getContentAsString();
        token = objectMapper.readTree(response).get("data").get("token").asText();
    }

    @Test
    void testGetCategories() throws Exception {
        mockMvc.perform(get("/api/categories")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test
    void testGetCategoriesByType() throws Exception {
        mockMvc.perform(get("/api/categories")
                .param("type", "1")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testCreateCategory() throws Exception {
        CategoryRequest request = new CategoryRequest();
        request.setName("Test Category");
        request.setIcon("Star");
        request.setType(1);
        request.setSortOrder(99);

        mockMvc.perform(post("/api/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Test Category"));
    }

    @Test
    void testUpdateCategory() throws Exception {
        // First create a category
        CategoryRequest createRequest = new CategoryRequest();
        createRequest.setName("Original Name");
        createRequest.setIcon("Star");
        createRequest.setType(1);

        MvcResult createResult = mockMvc.perform(post("/api/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Long categoryId = objectMapper.readTree(response).get("data").get("id").asLong();

        // Update the category
        CategoryRequest updateRequest = new CategoryRequest();
        updateRequest.setName("Updated Name");
        updateRequest.setIcon("Heart");
        updateRequest.setType(1);

        mockMvc.perform(put("/api/categories/" + categoryId)
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("Updated Name"));
    }

    @Test
    void testDeleteCategory() throws Exception {
        // First create a category
        CategoryRequest createRequest = new CategoryRequest();
        createRequest.setName("To Delete");
        createRequest.setIcon("Trash");
        createRequest.setType(2);

        MvcResult createResult = mockMvc.perform(post("/api/categories")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isOk())
                .andReturn();

        String response = createResult.getResponse().getContentAsString();
        Long categoryId = objectMapper.readTree(response).get("data").get("id").asLong();

        // Delete the category
        mockMvc.perform(delete("/api/categories/" + categoryId)
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
