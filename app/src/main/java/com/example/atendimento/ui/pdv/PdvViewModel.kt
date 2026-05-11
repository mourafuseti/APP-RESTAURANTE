package com.example.atendimento.ui.pdv

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.atendimento.data.entity.*
import com.example.atendimento.data.repository.RestauranteRepository
import kotlinx.coroutines.launch

data class ItemCarrinho(val produto: Produto, var quantidade: Int, var obs: String = "") {
    val subtotal: Double get() = produto.preco * quantidade
}

class PdvViewModel(private val repo: RestauranteRepository) : ViewModel() {

    val categorias = repo.categorias

    private val _catFiltroId = MutableLiveData<Int?>(null)

    val produtosFiltrados: LiveData<List<Produto>> = MediatorLiveData<List<Produto>>().also { med ->
        fun atualizar() {
            val lista = repo.produtosDisponiveis.value ?: emptyList()
            val cat = _catFiltroId.value
            med.value = if (cat == null) lista else lista.filter { it.categoriaId == cat }
        }
        med.addSource(repo.produtosDisponiveis) { atualizar() }
        med.addSource(_catFiltroId) { atualizar() }
    }

    private val _carrinho = MutableLiveData<MutableList<ItemCarrinho>>(mutableListOf())
    val carrinho: LiveData<MutableList<ItemCarrinho>> = _carrinho

    val totalCarrinho: LiveData<Double> = _carrinho.map { lista ->
        lista.sumOf { it.subtotal }
    }

    fun filtrarCategoria(catId: Int?) { _catFiltroId.value = catId }

    fun adicionarAoCarrinho(produto: Produto, qtd: Int = 1) {
        val lista = _carrinho.value ?: mutableListOf()
        val existente = lista.find { it.produto.id == produto.id }
        if (existente != null) existente.quantidade += qtd else lista.add(ItemCarrinho(produto, qtd))
        _carrinho.value = lista
    }

    fun removerDoCarrinho(item: ItemCarrinho) {
        val lista = _carrinho.value ?: return
        lista.remove(item)
        _carrinho.value = lista
    }

    fun aumentarQuantidade(item: ItemCarrinho) {
        val lista = _carrinho.value ?: return
        lista.find { it.produto.id == item.produto.id }?.quantidade++
        _carrinho.value = lista
    }

    fun diminuirQuantidade(item: ItemCarrinho) {
        val lista = _carrinho.value ?: return
        val existente = lista.find { it.produto.id == item.produto.id } ?: return
        if (existente.quantidade <= 1) lista.remove(existente) else existente.quantidade--
        _carrinho.value = lista
    }

    fun limparCarrinho() { _carrinho.value = mutableListOf() }

    fun finalizarVenda(nomeCliente: String, forma: String, recebido: Double, onFinalizado: (Double) -> Unit) {
        val lista = _carrinho.value ?: return
        if (lista.isEmpty()) return
        val total = lista.sumOf { it.subtotal }
        val troco = if (forma == "Dinheiro" || forma == "Misto") maxOf(0.0, recebido - total) else 0.0
        viewModelScope.launch {
            val pedidoId = repo.criarPedidoBalcao(nomeCliente)
            lista.forEach { item -> repo.adicionarItem(pedidoId, item.produto, item.quantidade, item.obs) }
            repo.fecharConta(pedidoId, null, forma, recebido, troco)
            limparCarrinho()
            onFinalizado(total)
        }
    }

    class Factory(private val repo: RestauranteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return PdvViewModel(repo) as T
        }
    }
}
