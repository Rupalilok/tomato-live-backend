package com.tomato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createOrderShouldReturn201() throws Exception {
        mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Pizza\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.item").value("Pizza"))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void getUnknownOrderShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAndGetOrderShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Burger\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());
        long orderId = json.get("id").asLong();

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value("Burger"));
    }

    @Test
    void createAndUpdateOrderShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Pizza\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());
        long orderId = json.get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Updated Pizza\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value("Updated Pizza"));
    }

    @Test
    void createAndDeleteOrderShouldReturn200() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Burger\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());
        long orderId = json.get("id").asLong();

        mockMvc.perform(delete("/api/orders/" + orderId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isNotFound());
    }

    // V5 - Assign Delivery Partner
    @Test
    void assignDeliveryPartnerShouldReturn200() throws Exception {

        MvcResult orderResult = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Tomato\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode orderJson = objectMapper.readTree(
                orderResult.getResponse().getContentAsString());
        long orderId = orderJson.get("id").asLong();

        MvcResult partnerResult = mockMvc.perform(
                post("/api/delivery-partners")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Rahul\",\"phone\":\"9876543210\","
                        + "\"vehicleNumber\":\"TS09AB1234\","
                        + "\"status\":\"AVAILABLE\"}"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode partnerJson = objectMapper.readTree(
                partnerResult.getResponse().getContentAsString());
        long partnerId = partnerJson.get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId
                + "/assign/" + partnerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId))
                .andExpect(jsonPath("$.deliveryPartnerId").value(partnerId))
                .andExpect(jsonPath("$.deliveryPartnerName").value("Rahul"));

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.deliveryPartnerId").value(partnerId))
                .andExpect(jsonPath("$.deliveryPartnerName").value("Rahul"));
    }

    @Test
    void assignUnknownOrderShouldReturn404() throws Exception {
        mockMvc.perform(put("/api/orders/999999/assign/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void assignUnknownPartnerShouldReturn404() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Potato\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());
        long orderId = json.get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId
                + "/assign/999999"))
                .andExpect(status().isNotFound());
    }

    // V6 - Update Order Status
    @Test
    void updateOrderStatusShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Pizza\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());
        long orderId = json.get("id").asLong();

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACCEPTED"));
    }
    @Test
    void updateOrderStatusWithUnknownOrderShouldReturn404()
            throws Exception {

        mockMvc.perform(patch("/api/orders/999999/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ACCEPTED\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateOrderStatusWithInvalidTransitionShouldReturn400()
            throws Exception {

        MvcResult result = mockMvc.perform(post("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Pizza\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long orderId = json.get("id").asLong();

        mockMvc.perform(patch("/api/orders/" + orderId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"DELIVERED\"}"))
                .andExpect(status().isBadRequest());
    }
}