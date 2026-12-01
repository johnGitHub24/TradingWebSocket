package com.trading.ws.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ORDER／QUOTE REST 整合（成對單元 Case）。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Tag("integration")
@DisplayName("Order/Quote REST 整合")
class OrderQuoteIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("QUOTE-001：GET /api/v1/quotes/AAPL")
    void quoteGet() throws Exception {
        mockMvc.perform(get("/api/v1/quotes/AAPL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.symbol").value("AAPL"))
                .andExpect(jsonPath("$.last").exists());
    }

    @Test
    @DisplayName("QUOTE-001 錯誤：未知代號 400")
    void quoteUnknown() throws Exception {
        mockMvc.perform(get("/api/v1/quotes/ZZZZ"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("WS-003 輔助：POST tick 回 pushed=true")
    void tickPush() throws Exception {
        mockMvc.perform(post("/api/v1/quotes/AAPL/tick"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pushed").value(true))
                .andExpect(jsonPath("$.topic").value("/topic/quotes"));
    }

    @Test
    @DisplayName("ORDER-001：下單 201 ACCEPTED；ORDER-002 可查")
    void placeAndGet() throws Exception {
        String body = """
                {"symbol":"AAPL","side":"BUY","price":190.5,"quantity":5}
                """;
        MvcResult created = mockMvc.perform(post("/api/v1/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACCEPTED"))
                .andReturn();
        JsonNode node = objectMapper.readTree(created.getResponse().getContentAsString());
        String orderId = node.get("orderId").asText();
        assertThat(orderId).startsWith("ORD-");

        mockMvc.perform(get("/api/v1/orders/" + orderId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(orderId));
    }

    @Test
    @DisplayName("ORDER-002：查無單 404")
    void orderNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/orders/ORD-MISSING"))
                .andExpect(status().isNotFound());
    }
}
