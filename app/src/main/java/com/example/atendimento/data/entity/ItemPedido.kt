package com.example.atendimento.data.entity

enum class StatusItem { PENDENTE, EM_PREPARO, PRONTO, ENTREGUE, CANCELADO }

data class ItemPedido(
    val id: Int = 0,
    val pedidoId: Int,
    val produtoId: Int,
    val nomeProduto: String,
    val quantidade: Int,
    val precoUnitario: Double,
    val observacao: String = "",
    val status: StatusItem = StatusItem.PENDENTE,
    val dataHora: Long = System.currentTimeMillis()
) {
    val subtotal: Double get() = quantidade * precoUnitario
}
