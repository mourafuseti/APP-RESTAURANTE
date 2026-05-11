package com.example.atendimento.ui.pdv

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.databinding.ItemPdvProdutoBinding
import java.text.NumberFormat
import java.util.Locale

class PdvProdutoAdapter(
    private val onClick: (Produto) -> Unit
) : ListAdapter<Produto, PdvProdutoAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    private var qtdNoCarrinho: Map<Int, Int> = emptyMap()

    fun atualizarCarrinho(carrinho: List<ItemCarrinho>) {
        qtdNoCarrinho = carrinho.associate { it.produto.id to it.quantidade }
        notifyDataSetChanged()
    }

    inner class VH(val binding: ItemPdvProdutoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(produto: Produto) {
            binding.tvNome.text = produto.nome
            binding.tvPreco.text = fmt.format(produto.preco)
            binding.tvInicial.text = produto.nome.firstOrNull()?.uppercase() ?: "?"

            val qtd = qtdNoCarrinho[produto.id] ?: 0
            if (qtd > 0) {
                binding.tvQtdeCarrinho.visibility = View.VISIBLE
                binding.tvQtdeCarrinho.text = "×$qtd no carrinho"
            } else {
                binding.tvQtdeCarrinho.visibility = View.GONE
            }

            binding.root.setOnClickListener { onClick(produto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemPdvProdutoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<Produto>() {
        override fun areItemsTheSame(a: Produto, b: Produto) = a.id == b.id
        override fun areContentsTheSame(a: Produto, b: Produto) = a == b
    }
}
