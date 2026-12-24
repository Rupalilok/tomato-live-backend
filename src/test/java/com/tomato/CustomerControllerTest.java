package com.tomato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createCustomerShouldReturn200() throws Exception {

        mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Amit\",\"email\":\"amit@test.com\",\"phone\":\"9876543210\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Amit"));
    }

    @Test
    void getAllCustomersShouldReturn200() throws Exception {

        mockMvc.perform(get("/api/customers"))
                .andExpect(status().isOk());
    }

    @Test
    void createAndGetCustomerShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rahul\",\"email\":\"rahul@test.com\",\"phone\":\"9876543211\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long customerId = json.get("id").asLong();

        mockMvc.perform(get("/api/customers/" + customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rahul"));
    }

    @Test
    void createAndUpdateCustomerShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Priya\",\"email\":\"priya@test.com\",\"phone\":\"9876543212\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long customerId = json.get("id").asLong();

        mockMvc.perform(put("/api/customers/" + customerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Priya Updated\",\"email\":\"priya@test.com\",\"phone\":\"9876543213\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya Updated"));
    }

    @Test
    void createAndDeleteCustomerShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Neha\",\"email\":\"neha@test.com\",\"phone\":\"9876543214\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long customerId = json.get("id").asLong();

        mockMvc.perform(delete("/api/customers/" + customerId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/customers/" + customerId))
        .andExpect(status().isNotFound());
    }
}
