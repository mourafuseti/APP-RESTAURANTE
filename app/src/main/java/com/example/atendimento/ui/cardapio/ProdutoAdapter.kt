package com.example.atendimento.ui.cardapio

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.databinding.ItemProdutoCardapioBinding
import java.text.NumberFormat
import java.util.Locale

class ProdutoAdapter(
    private val onEditar: (Produto) -> Unit,
    private val onToggle: (Produto) -> Unit,
    private val onExcluir: (Produto) -> Unit
) : ListAdapter<Produto, ProdutoAdapter.VH>(Diff()) {

    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    inner class VH(val binding: ItemProdutoCardapioBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(produto: Produto) {
            binding.tvNome.text = produto.nome
            binding.tvPreco.text = fmt.format(produto.preco)
            binding.tvDescricao.text = produto.descricao.ifEmpty { "Sem descrição" }
            binding.switchDisponivel.isChecked = produto.disponivel
            binding.switchDisponivel.setOnCheckedChangeListener(null)
            binding.switchDisponivel.setOnCheckedChangeListener { _, _ -> onToggle(produto) }
            binding.root.setOnClickListener { onEditar(produto) }
            binding.btnExcluir.setOnClickListener { onExcluir(produto) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        ItemProdutoCardapioBinding.inflate(LayoutInflater.from(parent.context), parent, false)
    )

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    class Diff : DiffUtil.ItemCallback<Produto>() {
        override fun areItemsTheSame(a: Produto, b: Produto) = a.id == b.id
        override fun areContentsTheSame(a: Produto, b: Produto) = a == b
    }
}
