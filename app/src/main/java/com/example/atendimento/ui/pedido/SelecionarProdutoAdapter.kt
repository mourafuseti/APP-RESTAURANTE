package com.example.atendimento.ui.pedido

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.databinding.ItemSelecionarProdutoBinding
import java.text.NumberFormat
import java.util.Locale

class SelecionarProdutoAdapter(
    private val onClick: (Produto) -> Unit
) : ListAdapter<Produto, SelecionarProdutoAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class VH(val binding: ItemSelecionarProdutoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(produto: Produto) {
            binding.tvNome.text = produto.nome
            binding.tvPreco.text = fmt.format(produto.preco)
            binding.root.setOnClickListener { onClick(produto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemSelecionarProdutoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<Produto>() {
        override fun areItemsTheSame(a: Produto, b: Produto) = a.id == b.id
        override fun areContentsTheSame(a: Produto, b: Produto) = a == b
    }
}
