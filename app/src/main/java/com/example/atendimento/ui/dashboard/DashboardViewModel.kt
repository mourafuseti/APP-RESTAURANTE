package com.example.atendimento.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.atendimento.data.repository.RestauranteRepository

class DashboardViewModel(private val repo: RestauranteRepository) : ViewModel() {
    val mesasLivres = repo.mesasLivres
    val mesasOcupadas = repo.mesasOcupadas
    val pedidosAtivos = repo.pedidosAtivosCount
    val totalDia = repo.totalDia

    class Factory(private val repo: RestauranteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repo) as T
        }
    }
}
