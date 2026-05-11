package com.example.atendimento.ui.pedido

import androidx.lifecycle.*
import com.example.atendimento.data.entity.*
import com.example.atendimento.data.repository.RestauranteRepository
import kotlinx.coroutines.launch

class PedidoViewModel(private val repo: RestauranteRepository, val pedidoId: Int) : ViewModel() {

    private val _itens = MutableLiveData<List<ItemPedido>>(emptyList())
    val itens: LiveData<List<ItemPedido>> = _itens

    val produtos = repo.produtosDisponiveis
    val categorias = repo.categorias

    private val _pedido = MutableLiveData<Pedido?>()
    val pedido: LiveData<Pedido?> = _pedido

    init {
        carregarPedido()
        carregarItens()
    }

    private fun carregarPedido() {
        viewModelScope.launch {
            _pedido.value = repo.getPedidoById(pedidoId)
        }
    }

    fun carregarItens() {
        viewModelScope.launch {
            val liveItens = repo.itensDoPedido(pedidoId)
            liveItens.observeForever { _itens.value = it }
        }
    }

    fun calcularTotal(itens: List<ItemPedido>, pedido: Pedido?): Double {
        val totalItens = itens.filter { it.status != StatusItem.CANCELADO }.sumOf { it.subtotal }
        val totalCover = if (pedido?.cobrarCover == true) (pedido.qtdeCover * pedido.valorCover) else 0.0
        return totalItens + totalCover
    }

    fun adicionarItem(produto: Produto, quantidade: Int, obs: String) {
        viewModelScope.launch {
            repo.adicionarItem(pedidoId, produto, quantidade, obs)
            carregarItens()
        }
    }

    fun removerItem(item: ItemPedido) {
        viewModelScope.launch {
            repo.removerItem(item.id)
            carregarItens()
        }
    }

    fun pedirConta(mesaId: Int?) {
        viewModelScope.launch {
            repo.pedirConta(pedidoId, mesaId)
            carregarPedido()
        }
    }

    fun fecharConta(mesaId: Int?, forma: String, recebido: Double, troco: Double,
                    onFechado: (pedido: com.example.atendimento.data.entity.Pedido, itens: List<ItemPedido>) -> Unit) {
        viewModelScope.launch {
            val pedidoFechado = repo.fecharConta(pedidoId, mesaId, forma, recebido, troco)
            val itensFechados = repo.getItensDoPedidoSync(pedidoId)
            if (pedidoFechado != null) onFechado(pedidoFechado, itensFechados)
        }
    }

    class Factory(private val repo: RestauranteRepository, private val pedidoId: Int) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return PedidoViewModel(repo, pedidoId) as T
        }
    }
}
