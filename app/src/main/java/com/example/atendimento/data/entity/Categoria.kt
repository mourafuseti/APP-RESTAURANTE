package com.example.atendimento.data.entity

data class Categoria(
    val id: Int = 0,
    val nome: String,
    val emoji: String = "🍽️",
    val ordem: Int = 0
)
