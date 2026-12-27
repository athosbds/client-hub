package com.clienthub.dto

data class ExitValidationResponse(
    val allowed: Boolean,
    val reason: String,
    val message: String,
    val quote: QuoteResponse?
)
