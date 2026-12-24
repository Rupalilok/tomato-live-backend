package com.tomato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
public class DeliveryTrackingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void createTrackingShouldReturn200() throws Exception {
        mockMvc.perform(post("/api/delivery-tracking")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":1,\"deliveryPartnerId\":1,"
                        + "\"latitude\":17.385,\"longitude\":78.486,"
                        + "\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk());
    }

    @Test
    public void getAllTrackingShouldReturn200() throws Exception {
        mockMvc.perform(get("/api/delivery-tracking"))
                .andExpect(status().isOk());
    }

    @Test
    public void createAndGetTrackingShouldReturn200() throws Exception {
        String response = mockMvc.perform(post("/api/delivery-tracking")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":2,\"deliveryPartnerId\":1,"
                        + "\"latitude\":17.385,\"longitude\":78.486,"
                        + "\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder().build()
                .readTree(response).get("id").asLong();

        mockMvc.perform(get("/api/delivery-tracking/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(2));
    }

    @Test
    public void createAndUpdateTrackingShouldReturn200() throws Exception {
        String response = mockMvc.perform(post("/api/delivery-tracking")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":3,\"deliveryPartnerId\":1,"
                        + "\"latitude\":17.385,\"longitude\":78.486,"
                        + "\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder().build()
                .readTree(response).get("id").asLong();

        mockMvc.perform(put("/api/delivery-tracking/" + id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":3,\"deliveryPartnerId\":1,"
                        + "\"latitude\":17.400,\"longitude\":78.500,"
                        + "\"status\":\"DELIVERED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DELIVERED"));
    }

    @Test
    public void createAndDeleteTrackingShouldReturn200() throws Exception {
        String response = mockMvc.perform(post("/api/delivery-tracking")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"orderId\":4,\"deliveryPartnerId\":1,"
                        + "\"latitude\":17.385,\"longitude\":78.486,"
                        + "\"status\":\"PICKED_UP\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Long id = com.fasterxml.jackson.databind.json.JsonMapper
                .builder().build()
                .readTree(response).get("id").asLong();

        mockMvc.perform(delete("/api/delivery-tracking/" + id))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/delivery-tracking/" + id))
                .andExpect(status().isNotFound());
    }
}
