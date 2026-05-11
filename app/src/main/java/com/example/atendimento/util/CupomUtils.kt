package com.example.atendimento.util

import com.example.atendimento.data.entity.ItemPedido
import com.example.atendimento.data.entity.Pedido
import com.example.atendimento.data.entity.StatusItem
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object CupomUtils {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    private val dtFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

    fun gerar(pedido: Pedido, itens: List<ItemPedido>, nomeRestaurante: String = "RestaurantePDV"): String {
        val sb = StringBuilder()
        val linha = "================================"
        val sep   = "--------------------------------"

        sb.appendLine(linha)
        sb.appendLine(centralizar(nomeRestaurante, 32))
        sb.appendLine(linha)

        if (pedido.mesaNumero != null) {
            sb.appendLine("Mesa: ${pedido.mesaNumero}".padEnd(16) + "Garçom: ${pedido.garcom.ifEmpty { "—" }}")
        } else {
            sb.appendLine("Balcão")
            if (pedido.nomeCliente.isNotEmpty()) sb.appendLine("Cliente: ${pedido.nomeCliente}")
        }
        val dataFmt = dtFmt.format(Date(pedido.dataHoraFechamento ?: pedido.dataHoraAbertura))
        sb.appendLine("Data: $dataFmt")
        sb.appendLine(sep)
        sb.appendLine("ITEM".padEnd(20) + "QTD".padStart(4) + "TOTAL".padStart(8))
        sb.appendLine(sep)

        val ativos = itens.filter { it.status != StatusItem.CANCELADO }
        ativos.forEach { item ->
            val nome = item.nomeProduto.take(20).padEnd(20)
            val qtd = item.quantidade.toString().padStart(4)
            val total = fmt.format(item.subtotal).padStart(8)
            sb.appendLine("$nome$qtd$total")
            if (item.observacao.isNotEmpty()) sb.appendLine("  * ${item.observacao}")
        }

        if (pedido.cobrarCover && pedido.qtdeCover > 0) {
            val nome = "Cover (${pedido.qtdeCover} px)".padEnd(20)
            val total = fmt.format(pedido.qtdeCover * pedido.valorCover).padStart(12)
            sb.appendLine("$nome$total")
        }

        sb.appendLine(sep)
        val totalStr = fmt.format(pedido.totalPago ?: 0.0)
        sb.appendLine("TOTAL:".padEnd(24) + totalStr.padStart(8))
        sb.appendLine(sep)
        sb.appendLine("PAGAMENTO: ${pedido.formaPagamento}")
        if (pedido.troco > 0) {
            sb.appendLine("RECEBIDO:".padEnd(24) + fmt.format(pedido.valorRecebido).padStart(8))
            sb.appendLine("TROCO:".padEnd(24) + fmt.format(pedido.troco).padStart(8))
        }
        sb.appendLine(linha)
        sb.appendLine(centralizar("Obrigado pela preferência!", 32))
        sb.appendLine(linha)

        return sb.toString()
    }

    private fun centralizar(texto: String, largura: Int): String {
        if (texto.length >= largura) return texto
        val pad = (largura - texto.length) / 2
        return " ".repeat(pad) + texto
    }
}
