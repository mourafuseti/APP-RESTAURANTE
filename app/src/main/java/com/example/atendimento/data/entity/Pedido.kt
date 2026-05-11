package com.example.atendimento.data.entity

enum class TipoPedido { MESA, BALCAO, DELIVERY }
enum class StatusPedido { ABERTO, EM_PREPARO, PRONTO, CONTA_PEDIDA, FECHADO, CANCELADO }

data class Pedido(
    val id: Int = 0,
    val mesaId: Int? = null,
    val mesaNumero: Int? = null,
    val tipo: TipoPedido = TipoPedido.MESA,
    val status: StatusPedido = StatusPedido.ABERTO,
    val garcom: String = "",
    val cobrarCover: Boolean = false,
    val qtdeCover: Int = 0,
    val valorCover: Double = 5.0,
    val nomeCliente: String = "",
    val observacaoGeral: String = "",
    val dataHoraAbertura: Long = System.currentTimeMillis(),
    val dataHoraFechamento: Long? = null,
    val totalPago: Double? = null,
    val formaPagamento: String = "",
    val valorRecebido: Double = 0.0,
    val troco: Double = 0.0
)
