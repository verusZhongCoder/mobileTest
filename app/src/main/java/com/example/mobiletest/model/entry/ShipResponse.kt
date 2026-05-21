package com.example.mobiletest.model.entry

data class ShipResponse(
    val shipReference: String = "",
    val shipToken: String = "",
    val canIssueTicketChecking: Boolean = false,
    val expiryTime: String = "",
    val duration: Int = 0,
    val segments: List<Segment> = emptyList<Segment>()
)
