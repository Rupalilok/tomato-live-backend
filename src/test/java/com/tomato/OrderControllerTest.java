package com.tomato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class OrderControllerTest {

    private static final String TEST_RUN_ID =
            UUID.randomUUID().toString();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private MockHttpServletRequestBuilder createOrder(
            String item, String key) {

        return post("/api/orders")
                .header("Idempotency-Key", key + "-" + TEST_RUN_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"" + item + "\"}");
    }

    @Test
    void createOrderShouldReturn201() throws Exception {
        mockMvc.perform(createOrder("Pizza", "test-create-001"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.item").value("Pizza"))
                .andExpect(jsonPath("$.status").value("PLACED"));
    }

    @Test
    void duplicateRequestShouldReturnSameOrder() throws Exception {

        MvcResult firstResult = mockMvc.perform(
                createOrder("Pizza", "test-duplicate-001"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode firstJson = objectMapper.readTree(
                firstResult.getResponse().getContentAsString());

        long firstOrderId = firstJson.get("id").asLong();

        MvcResult secondResult = mockMvc.perform(
                createOrder("Pizza", "test-duplicate-001"))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode secondJson = objectMapper.readTree(
                secondResult.getResponse().getContentAsString());

        org.junit.jupiter.api.Assertions.assertEquals(
                firstOrderId, secondJson.get("id").asLong());
    }

    @Test
    void duplicateKeyWithDifferentItemShouldReturnSameOrder()
            throws Exception {

        String key = "test-different-item-" + TEST_RUN_ID;

        MvcResult firstResult = mockMvc.perform(
                createOrder("Pizza", key))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode firstJson = objectMapper.readTree(
                firstResult.getResponse().getContentAsString());

        long firstOrderId = firstJson.get("id").asLong();

        MvcResult secondResult = mockMvc.perform(
                createOrder("Burger", key))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode secondJson = objectMapper.readTree(
                secondResult.getResponse().getContentAsString());

        org.junit.jupiter.api.Assertions.assertEquals(
                firstOrderId, secondJson.get("id").asLong());

        org.junit.jupiter.api.Assertions.assertEquals(
                "Pizza", secondJson.get("item").asText());
    }

    @Test
    void createOrderWithEmptyItemShouldReturn400()
            throws Exception {

        mockMvc.perform(post("/api/orders")
                .header("Idempotency-Key",
                        "test-empty-item-" + TEST_RUN_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUnknownOrderShouldReturn404() throws Exception {
        mockMvc.perform(get("/api/orders/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createAndGetOrderShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(
                createOrder("Burger", "test-get-001"))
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

        MvcResult result = mockMvc.perform(
                createOrder("Pizza", "test-update-001"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long orderId = json.get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"item\":\"Updated Pizza\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value("Updated Pizza"));

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.item").value("Updated Pizza"));
    }

    @Test
    void createAndDeleteOrderShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(
                createOrder("Burger", "test-delete-001"))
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

    @Test
    void assignDeliveryPartnerShouldReturn200() throws Exception {

        MvcResult orderResult = mockMvc.perform(
                createOrder("Tomato", "test-assign-001"))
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
                .andDo(print());

        mockMvc.perform(get("/api/orders/" + orderId))
                .andExpect(status().isOk())
                .andDo(print());
    }

    @Test
    void assignUnknownOrderShouldReturn404() throws Exception {
        mockMvc.perform(put("/api/orders/999999/assign/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void assignUnknownPartnerShouldReturn404() throws Exception {

        MvcResult result = mockMvc.perform(
                createOrder("Potato", "test-partner-001"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long orderId = json.get("id").asLong();

        mockMvc.perform(put("/api/orders/" + orderId
                + "/assign/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateOrderStatusShouldReturn200() throws Exception {

        MvcResult result = mockMvc.perform(
                createOrder("Pizza", "test-status-001"))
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

        MvcResult result = mockMvc.perform(
                createOrder("Pizza", "test-invalid-status-001"))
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

    @Test
    void completeOrderStatusFlowShouldWork() throws Exception {

        MvcResult result = mockMvc.perform(
                createOrder("Test Pizza", "test-full-flow-001"))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(
                result.getResponse().getContentAsString());

        long orderId = json.get("id").asLong();

        String[] statuses = {
            "ACCEPTED",
            "READY",
            "PICKED_UP",
            "DELIVERED"
        };

        for (String nextStatus : statuses) {

            mockMvc.perform(patch(
                    "/api/orders/" + orderId + "/status")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{\"status\":\"" + nextStatus + "\"}"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value(nextStatus));
        }
    }
}