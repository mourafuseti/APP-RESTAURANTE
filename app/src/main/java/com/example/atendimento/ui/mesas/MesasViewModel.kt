package com.example.atendimento.ui.mesas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.atendimento.data.entity.Mesa
import com.example.atendimento.data.entity.StatusMesa
import com.example.atendimento.data.repository.RestauranteRepository
import kotlinx.coroutines.launch

class MesasViewModel(private val repo: RestauranteRepository) : ViewModel() {
    val mesas = repo.mesas

    fun abrirMesa(mesa: Mesa, garcom: String, cobrarCover: Boolean, qtdeCover: Int, valorCover: Double, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val pedidoId = repo.abrirMesa(mesa, garcom, cobrarCover, qtdeCover, valorCover)
            onResult(pedidoId)
        }
    }

    fun adicionarMesa(numero: Int, capacidade: Int) {
        repo.inserirMesa(Mesa(numero = numero, capacidade = capacidade))
    }

    fun excluirMesa(mesa: Mesa) { repo.excluirMesa(mesa.id) }

    fun reservarMesa(mesa: Mesa) {
        repo.atualizarMesa(mesa.copy(status = StatusMesa.RESERVADA))
    }

    fun liberarMesa(mesa: Mesa) {
        repo.atualizarMesa(mesa.copy(status = StatusMesa.LIVRE, pedidoAbertoId = null, garcom = ""))
        mesa.pedidoAbertoId?.let { repo.atualizarStatusMesa(mesa.id, StatusMesa.LIVRE, null) }
    }

    class Factory(private val repo: RestauranteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return MesasViewModel(repo) as T
        }
    }
}
