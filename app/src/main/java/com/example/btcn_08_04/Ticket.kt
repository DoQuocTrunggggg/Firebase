package com.example.btcn_08_04

data class Ticket(
    val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val theaterName: String = "",
    val showtime: String = "",
    val seatNumber: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
