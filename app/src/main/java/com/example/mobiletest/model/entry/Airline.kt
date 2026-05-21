package com.example.mobiletest.model.entry

data class Airline(
    val destination: Airport = Airport(),
    val destinationCity: String = "",
    val origin: Airport = Airport(),
    val originCity: String = ""
)
