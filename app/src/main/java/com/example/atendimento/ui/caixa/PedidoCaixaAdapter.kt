package com.example.atendimento.ui.caixa

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.data.entity.Pedido
import com.example.atendimento.databinding.ItemPedidoCaixaBinding
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PedidoCaixaAdapter(
    private val onReimprimir: (Pedido) -> Unit
) : ListAdapter<Pedido, PedidoCaixaAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    private val dtFmt = SimpleDateFormat("HH:mm", Locale("pt", "BR"))

    inner class VH(val binding: ItemPedidoCaixaBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(pedido: Pedido) {
            val hora = dtFmt.format(Date(pedido.dataHoraFechamento ?: pedido.dataHoraAbertura))
            val origem = if (pedido.mesaNumero != null) "Mesa ${pedido.mesaNumero}" else "Balcão"
            binding.tvOrigemHora.text = "$origem — $hora"
            binding.tvFormaPagamento.text = pedido.formaPagamento.ifEmpty { "—" }
            val gc = pedido.garcom.ifEmpty { pedido.nomeCliente }
            binding.tvGarcomCliente.text = gc.ifEmpty { "" }
            binding.tvTotalPedido.text = fmt.format(pedido.totalPago ?: 0.0)
            binding.btnReimprimir.setOnClickListener { onReimprimir(pedido) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemPedidoCaixaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<Pedido>() {
        override fun areItemsTheSame(a: Pedido, b: Pedido) = a.id == b.id
        override fun areContentsTheSame(a: Pedido, b: Pedido) = a == b
    }
}
