package com.example.atendimento.data.entity

data class Produto(
    val id: Int = 0,
    val nome: String,
    val categoriaId: Int? = null,
    val preco: Double,
    val descricao: String = "",
    val disponivel: Boolean = true,
    val tempoPreparoMin: Int = 0
)
