package com.clienthub.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

@Configuration
class WebConfig : WebMvcConfigurer {
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/api/**")
            .allowedOrigins(
                "http://localhost:5173",
                "https://client-hub-clienthubapi.vercel.app"
            )
            .allowedMethods("GET", "POST", "OPTIONS")
            .allowedHeaders("Content-Type", "Idempotency-Key")
    }
}
