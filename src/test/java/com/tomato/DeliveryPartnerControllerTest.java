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
class DeliveryPartnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createPartnerShouldReturn200() throws Exception {
        mockMvc.perform(post("/api/delivery-partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rahul\",\"phone\":\"9876543210\",\"vehicleNumber\":\"MH27AB1234\",\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Rahul"));
    }

    @Test
    void getAllPartnersShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/delivery-partners"))
                .andExpect(status().isOk());
    }

    @Test
    void createAndGetPartnerShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/delivery-partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Amit\",\"phone\":\"9876543211\",\"vehicleNumber\":\"MH27CD5678\",\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        long partnerId = json.get("id").asLong();

        mockMvc.perform(get("/api/delivery-partners/" + partnerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Amit"));
    }

    @Test
    void createAndUpdatePartnerShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/delivery-partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Priya\",\"phone\":\"9876543212\",\"vehicleNumber\":\"MH27EF9012\",\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        long partnerId = json.get("id").asLong();

        mockMvc.perform(put("/api/delivery-partners/" + partnerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Priya Updated\",\"phone\":\"9876543213\",\"vehicleNumber\":\"MH27EF9012\",\"status\":\"BUSY\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Priya Updated"))
                .andExpect(jsonPath("$.status").value("BUSY"));
    }

    @Test
    void createAndDeletePartnerShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/delivery-partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Neha\",\"phone\":\"9876543214\",\"vehicleNumber\":\"MH27GH3456\",\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        long partnerId = json.get("id").asLong();

        mockMvc.perform(delete("/api/delivery-partners/" + partnerId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/delivery-partners/" + partnerId))
                .andExpect(status().isNotFound());
    }
}