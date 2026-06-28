package com.vulmo.app.data.remote.dto

/** One day's FX point from GET /api/fx/history. date is ISO yyyy-MM-dd. */
data class FxPointDto(
    val date: String,
    val rate: Double,
)

data class FxHistoryResponse(
    val from: String,
    val to: String,
    val points: List<FxPointDto>,
)
