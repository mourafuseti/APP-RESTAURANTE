package com.example.atendimento.ui.pedido

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.data.entity.ItemPedido
import com.example.atendimento.data.entity.StatusItem
import com.example.atendimento.databinding.ItemPedidoBinding
import java.text.NumberFormat
import java.util.Locale

class PedidoAdapter(
    private val onRemover: (ItemPedido) -> Unit
) : ListAdapter<ItemPedido, PedidoAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class VH(val binding: ItemPedidoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemPedido) {
            binding.tvNomeProduto.text = "${item.quantidade}x ${item.nomeProduto}"
            binding.tvSubtotal.text = fmt.format(item.subtotal)
            binding.tvObs.text = item.observacao.ifEmpty { "" }
            binding.tvStatus.text = when (item.status) {
                StatusItem.PENDENTE -> "Pendente"
                StatusItem.EM_PREPARO -> "Em preparo"
                StatusItem.PRONTO -> "Pronto"
                StatusItem.ENTREGUE -> "Entregue"
                StatusItem.CANCELADO -> "Cancelado"
            }
            if (item.status == StatusItem.CANCELADO) {
                binding.tvNomeProduto.paintFlags = binding.tvNomeProduto.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.tvSubtotal.text = ""
            } else {
                binding.tvNomeProduto.paintFlags = binding.tvNomeProduto.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
            binding.btnRemover.setOnClickListener { onRemover(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemPedidoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<ItemPedido>() {
        override fun areItemsTheSame(a: ItemPedido, b: ItemPedido) = a.id == b.id
        override fun areContentsTheSame(a: ItemPedido, b: ItemPedido) = a == b
    }
}
