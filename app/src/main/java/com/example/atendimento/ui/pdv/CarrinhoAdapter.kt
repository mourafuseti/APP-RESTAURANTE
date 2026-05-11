package com.example.atendimento.ui.pdv

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.databinding.ItemCarrinhoBinding
import java.text.NumberFormat
import java.util.Locale

class CarrinhoAdapter(
    private val onAumentar: (ItemCarrinho) -> Unit,
    private val onDiminuir: (ItemCarrinho) -> Unit,
    private val onRemover: (ItemCarrinho) -> Unit
) : ListAdapter<ItemCarrinho, CarrinhoAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class VH(val binding: ItemCarrinhoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ItemCarrinho) {
            binding.tvNome.text = item.produto.nome
            binding.tvPrecoUnit.text = "${fmt.format(item.produto.preco)} / un"
            binding.tvQtde.text = item.quantidade.toString()
            binding.tvSubtotal.text = fmt.format(item.subtotal)
            binding.btnAumentar.setOnClickListener { onAumentar(item) }
            binding.btnDiminuir.setOnClickListener { onDiminuir(item) }
            binding.btnRemover.setOnClickListener { onRemover(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemCarrinhoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<ItemCarrinho>() {
        override fun areItemsTheSame(a: ItemCarrinho, b: ItemCarrinho) = a.produto.id == b.produto.id
        override fun areContentsTheSame(a: ItemCarrinho, b: ItemCarrinho) =
            a.quantidade == b.quantidade && a.produto.id == b.produto.id
    }
}
