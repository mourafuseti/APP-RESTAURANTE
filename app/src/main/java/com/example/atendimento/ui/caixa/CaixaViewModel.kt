package com.example.atendimento.ui.caixa

import androidx.lifecycle.*
import com.example.atendimento.data.entity.ItemPedido
import com.example.atendimento.data.entity.Pedido
import com.example.atendimento.data.entity.StatusPedido
import com.example.atendimento.data.repository.RestauranteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class CaixaViewModel(private val repo: RestauranteRepository) : ViewModel() {

    private val diaSelecionado = Calendar.getInstance()

    private val _pedidosPeriodo = MutableLiveData<List<Pedido>>(emptyList())
    val pedidosPeriodo: LiveData<List<Pedido>> = _pedidosPeriodo

    private val _labelData = MutableLiveData<String>()
    val labelData: LiveData<String> = _labelData

    private val _totalPeriodo = MutableLiveData(0.0)
    val totalDia: LiveData<Double> = _totalPeriodo

    private val fmtLabel = SimpleDateFormat("EEE, dd/MM/yyyy", Locale("pt", "BR"))

    init { carregarDiaSelecionado() }

    fun setHoje() {
        diaSelecionado.timeInMillis = System.currentTimeMillis()
        carregarDiaSelecionado()
    }

    fun diaAnterior() {
        diaSelecionado.add(Calendar.DAY_OF_YEAR, -1)
        carregarDiaSelecionado()
    }

    fun diaProximo() {
        diaSelecionado.add(Calendar.DAY_OF_YEAR, 1)
        carregarDiaSelecionado()
    }

    fun setDia(year: Int, month: Int, day: Int) {
        diaSelecionado.set(year, month, day)
        carregarDiaSelecionado()
    }

    fun isHoje(): Boolean {
        val hoje = Calendar.getInstance()
        return diaSelecionado.get(Calendar.YEAR) == hoje.get(Calendar.YEAR) &&
               diaSelecionado.get(Calendar.DAY_OF_YEAR) == hoje.get(Calendar.DAY_OF_YEAR)
    }

    fun carregarItensPedido(pedidoId: Int, onResult: (List<ItemPedido>) -> Unit) {
        viewModelScope.launch {
            val itens = repo.getItensDoPedidoSync(pedidoId)
            onResult(itens)
        }
    }

    private fun carregarDiaSelecionado() {
        val inicio = inicioDoDia(diaSelecionado)
        val fim = fimDoDia(diaSelecionado)
        val label = if (isHoje()) "Hoje — ${fmtLabel.format(diaSelecionado.time)}"
                    else fmtLabel.format(diaSelecionado.time).replaceFirstChar { it.uppercase() }
        _labelData.value = label
        viewModelScope.launch {
            val pedidos = withContext(Dispatchers.IO) { repo.pedidosPorPeriodo(inicio, fim) }
            _pedidosPeriodo.value = pedidos
            _totalPeriodo.value = pedidos
                .filter { it.status == StatusPedido.FECHADO }
                .sumOf { it.totalPago ?: 0.0 }
        }
    }

    private fun inicioDoDia(cal: Calendar): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun fimDoDia(cal: Calendar): Long {
        val c = cal.clone() as Calendar
        c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59)
        c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999)
        return c.timeInMillis
    }

    class Factory(private val repo: RestauranteRepository) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return CaixaViewModel(repo) as T
        }
    }
}
