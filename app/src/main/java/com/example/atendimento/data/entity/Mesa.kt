package com.example.atendimento.data.entity

enum class StatusMesa { LIVRE, OCUPADA, CONTA_PEDIDA, RESERVADA }

data class Mesa(
    val id: Int = 0,
    val numero: Int,
    val capacidade: Int = 4,
    val status: StatusMesa = StatusMesa.LIVRE,
    val garcom: String = "",
    val pedidoAbertoId: Int? = null
)
