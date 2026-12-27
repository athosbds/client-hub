package com.clienthub.controller

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status

@SpringBootTest(properties = ["spring.profiles.active=prod"])
@AutoConfigureMockMvc
class ProductionCorsIntegrationTest {
    @Autowired lateinit var mockMvc: MockMvc

    @Test
    fun productionOriginCanCallApiWithoutCorsConfiguration() {
        mockMvc.perform(
            post("/api/v1/tickets/check-in")
                .header("Origin", "https://client-hub-clienthubapi.vercel.app")
                .contentType("application/json")
                .content("""{"plate":"PRD4E21","location":"Teste produção"}""")
        ).andExpect(status().isOk)
            .andExpect(header().string("Access-Control-Allow-Origin", "https://client-hub-clienthubapi.vercel.app"))
    }
}
