package com.vulmo.app.data.remote.dto

// Mirrors the web client's /api/chat contract (vulmo-front/src/api.ts).

data class ChatMessageDto(
    val role: String, // "user" | "assistant"
    val content: String,
)

data class ChatRequest(
    val messages: List<ChatMessageDto>,
)

data class ChatResponse(
    val reply: String,
)
