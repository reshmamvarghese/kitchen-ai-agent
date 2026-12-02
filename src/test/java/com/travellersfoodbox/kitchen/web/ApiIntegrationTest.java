package com.travellersfoodbox.kitchen.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.travellersfoodbox.kitchen.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.ZoneId;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "app.api-key=test-api-key",
        "app.dev-mode=true",
        "app.telegram.bot-token=",
        "app.telegram.chat-id="
})
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void menuEndpointReturnsFiveItems() throws Exception {
        mockMvc.perform(get("/tools/menu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(5))
                .andExpect(jsonPath("$.items[0].name").value("Chicken Roll"));
    }

    @Test
    void orderCreationRequiresApiKey() throws Exception {
        mockMvc.perform(post("/tools/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validOrderJson()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createsOrderCalculatesTotalAndSimulatesPayment() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/tools/orders")
                        .header("X-API-Key", "test-api-key")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validOrderJson()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalAmount").value(120.0))
                .andExpect(jsonPath("$.status").value("PENDING_PAYMENT"))
                .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String orderId = created.get("id").asText();

        mockMvc.perform(post("/dev/orders/{id}/pay", orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));

        mockMvc.perform(get("/tools/orders/{id}", orderId)
                        .header("X-API-Key", "test-api-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PAID"));
    }

    private String validOrderJson() throws Exception {
        String travelDate = LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(2).toString();
        return """
                {
                  "customerName": "Test Customer",
                  "whatsappNumber": "+910000000000",
                  "station": "SMVT",
                  "trainNumber": "12677",
                  "travelDate": "%s",
                  "stationArrivalTime": "18:30",
                  "items": [
                    {"itemName": "Chicken Roll", "quantity": 1}
                  ]
                }
                """.formatted(travelDate);
    }
}
