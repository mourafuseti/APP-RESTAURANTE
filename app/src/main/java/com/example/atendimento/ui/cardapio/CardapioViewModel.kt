package com.example.atendimento.ui.cardapio

import androidx.lifecycle.*
import com.example.atendimento.data.entity.Categoria
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.data.repository.RestauranteRepository

class CardapioViewModel(private val repo: RestauranteRepository) : ViewModel() {
    val produtos = repo.produtos
    val categorias = repo.categorias

    private val _categoriaSelecionada = MutableLiveData<Int?>(null)
    val categoriaSelecionada: LiveData<Int?> = _categoriaSelecionada

    val produtosFiltrados: LiveData<List<Produto>> = MediatorLiveData<List<Produto>>().apply {
        fun update() {
            val todos = produtos.value ?: emptyList()
            val catId = _categoriaSelecionada.value
            value = if (catId == null) todos else todos.filter { it.categoriaId == catId }
        }
        addSource(produtos) { update() }
        addSource(_categoriaSelecionada) { update() }
    }

    fun filtrarCategoria(catId: Int?) { _categoriaSelecionada.value = catId }

    fun salvarProduto(produto: Produto) {
        if (produto.id == 0) repo.inserirProduto(produto) else repo.atualizarProduto(produto)
    }

    fun toggleDisponibilidade(produto: Produto) {
        repo.atualizarProduto(produto.copy(disponivel = !produto.disponivel))
    }

    fun excluirProduto(produto: Produto) { repo.excluirProduto(produto.id) }

    fun salvarCategoria(categoria: Categoria) {
        if (categoria.id == 0) repo.inserirCategoria(categoria) else repo.atualizarCategoria(categoria)
    }

    class Factory(private val repo: RestauranteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CardapioViewModel(repo) as T
        }
    }
}
