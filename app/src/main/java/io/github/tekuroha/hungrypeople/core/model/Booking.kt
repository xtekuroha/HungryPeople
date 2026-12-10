package io.github.tekuroha.hungrypeople.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Booking(
    val name: String,
    val email: String,
    val phone: String,
    val people: Int,
    val date: String,
    val time: String
)
