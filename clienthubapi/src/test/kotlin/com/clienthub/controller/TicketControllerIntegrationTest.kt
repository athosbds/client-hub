package com.clienthub.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerIntegrationTest {
    @Autowired lateinit var mockMvc: MockMvc

    @Test fun checkInAndQuoteByCode() {
        val response = mockMvc.perform(
            post("/api/v1/tickets/check-in")
                .contentType("application/json")
                .content("""{"plate":"BRA2E19","location":"Estacionamento Central"}""")
        ).andExpect(status().isOk)
            .andExpect(jsonPath("$.identifier").isNotEmpty)
            .andExpect(jsonPath("$.plate").value("BRA2E19"))
            .andReturn().response.contentAsString

        val identifier = Regex("\"identifier\":\"([^\"]+)\"").find(response)!!.groupValues[1]
        mockMvc.perform(get("/api/v1/tickets/$identifier/quote"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.identifier").value(identifier))
            .andExpect(jsonPath("$.plate").value("BRA2E19"))
    }

    @Test fun invalidPlateReturnsProblemDetails() {
        mockMvc.perform(
            post("/api/v1/tickets/check-in")
                .contentType("application/json")
                .content("""{"plate":"INVALID","location":"Central"}""")
        ).andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.title").value("Erro de validação"))
            .andExpect(jsonPath("$.errors.plate").exists())
    }
}
