package com.example.atendimento.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.atendimento.data.db.DbHelper
import com.example.atendimento.data.entity.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class RestauranteRepository(private val db: DbHelper, private val scope: CoroutineScope) {

    private val _mesas = MutableLiveData<List<Mesa>>(emptyList())
    val mesas: LiveData<List<Mesa>> = _mesas

    private val _categorias = MutableLiveData<List<Categoria>>(emptyList())
    val categorias: LiveData<List<Categoria>> = _categorias

    private val _produtos = MutableLiveData<List<Produto>>(emptyList())
    val produtos: LiveData<List<Produto>> = _produtos

    private val _produtosDisponiveis = MutableLiveData<List<Produto>>(emptyList())
    val produtosDisponiveis: LiveData<List<Produto>> = _produtosDisponiveis

    private val _pedidosAtivos = MutableLiveData<List<Pedido>>(emptyList())
    val pedidosAtivos: LiveData<List<Pedido>> = _pedidosAtivos

    private val _mesasLivres = MutableLiveData(0)
    val mesasLivres: LiveData<Int> = _mesasLivres

    private val _mesasOcupadas = MutableLiveData(0)
    val mesasOcupadas: LiveData<Int> = _mesasOcupadas

    private val _pedidosAtivosCount = MutableLiveData(0)
    val pedidosAtivosCount: LiveData<Int> = _pedidosAtivosCount

    private val _totalDia = MutableLiveData(0.0)
    val totalDia: LiveData<Double> = _totalDia

    init {
        refreshAll()
    }

    fun refreshAll() {
        scope.launch(Dispatchers.IO) {
            val mesasList = db.getAllMesas()
            val catsList = db.getAllCategorias()
            val prodList = db.getAllProdutos()
            val prodDisp = db.getProdutosDisponiveis()
            val pedAtivos = db.getPedidosAtivos()
            val inicioDia = inicioDoDia()
            withContext(Dispatchers.Main) {
                _mesas.value = mesasList
                _categorias.value = catsList
                _produtos.value = prodList
                _produtosDisponiveis.value = prodDisp
                _pedidosAtivos.value = pedAtivos
                _mesasLivres.value = mesasList.count { it.status == StatusMesa.LIVRE }
                _mesasOcupadas.value = mesasList.count { it.status == StatusMesa.OCUPADA }
                _pedidosAtivosCount.value = pedAtivos.size
                _totalDia.value = db.totalDia(inicioDia)
            }
        }
    }

    // ─── Mesas ────────────────────────────────────────────────────────────────

    suspend fun abrirMesa(mesa: Mesa, garcom: String, cobrarCover: Boolean, qtdeCover: Int, valorCover: Double): Int =
        withContext(Dispatchers.IO) {
            val pedido = Pedido(
                mesaId = mesa.id, mesaNumero = mesa.numero, tipo = TipoPedido.MESA,
                garcom = garcom, cobrarCover = cobrarCover, qtdeCover = qtdeCover, valorCover = valorCover
            )
            val pedidoId = db.insertPedido(pedido).toInt()
            db.atualizarStatusMesa(mesa.id, StatusMesa.OCUPADA, pedidoId)
            refreshAll()
            pedidoId
        }

    fun inserirMesa(mesa: Mesa) { scope.launch(Dispatchers.IO) { db.insertMesa(mesa); refreshAll() } }
    fun atualizarMesa(mesa: Mesa) { scope.launch(Dispatchers.IO) { db.updateMesa(mesa); refreshAll() } }
    fun excluirMesa(id: Int) { scope.launch(Dispatchers.IO) { db.deleteMesa(id); refreshAll() } }
    fun atualizarStatusMesa(mesaId: Int, status: StatusMesa, pedidoId: Int?) {
        scope.launch(Dispatchers.IO) { db.atualizarStatusMesa(mesaId, status, pedidoId); refreshAll() }
    }

    // ─── Categorias ───────────────────────────────────────────────────────────

    fun inserirCategoria(cat: Categoria) { scope.launch(Dispatchers.IO) { db.insertCategoria(cat); refreshAll() } }
    fun atualizarCategoria(cat: Categoria) { scope.launch(Dispatchers.IO) { db.updateCategoria(cat); refreshAll() } }

    // ─── Produtos ─────────────────────────────────────────────────────────────

    fun inserirProduto(p: Produto) { scope.launch(Dispatchers.IO) { db.insertProduto(p); refreshAll() } }
    fun atualizarProduto(p: Produto) { scope.launch(Dispatchers.IO) { db.updateProduto(p); refreshAll() } }
    fun excluirProduto(id: Int) { scope.launch(Dispatchers.IO) { db.deleteProduto(id); refreshAll() } }

    // ─── Pedidos ──────────────────────────────────────────────────────────────

    suspend fun getPedidoById(id: Int): Pedido? = withContext(Dispatchers.IO) { db.getPedidoById(id) }

    suspend fun criarPedidoBalcao(nomeCliente: String): Int = withContext(Dispatchers.IO) {
        val id = db.insertPedido(Pedido(tipo = TipoPedido.BALCAO, nomeCliente = nomeCliente)).toInt()
        refreshAll()
        id
    }

    fun pedidosPorPeriodo(inicio: Long, fim: Long): List<Pedido> = db.getPedidosPorPeriodo(inicio, fim)

    // ─── Itens ────────────────────────────────────────────────────────────────

    fun itensDoPedido(pedidoId: Int): LiveData<List<ItemPedido>> {
        val liveData = MutableLiveData<List<ItemPedido>>(emptyList())
        scope.launch(Dispatchers.IO) {
            val itens = db.getItensDoPedido(pedidoId)
            withContext(Dispatchers.Main) { liveData.value = itens }
        }
        return liveData
    }

    suspend fun adicionarItem(pedidoId: Int, produto: Produto, quantidade: Int, obs: String): Long =
        withContext(Dispatchers.IO) {
            db.insertItem(ItemPedido(
                pedidoId = pedidoId, produtoId = produto.id, nomeProduto = produto.nome,
                quantidade = quantidade, precoUnitario = produto.preco, observacao = obs
            ))
        }

    suspend fun removerItem(id: Int) = withContext(Dispatchers.IO) { db.deleteItem(id) }

    suspend fun fecharConta(
        pedidoId: Int, mesaId: Int?,
        forma: String, recebido: Double, troco: Double
    ): Pedido? = withContext(Dispatchers.IO) {
        val itens = db.getItensDoPedido(pedidoId)
        val pedido = db.getPedidoById(pedidoId) ?: return@withContext null
        val totalItens = itens.filter { it.status != StatusItem.CANCELADO }.sumOf { it.subtotal }
        val totalCover = if (pedido.cobrarCover) pedido.qtdeCover * pedido.valorCover else 0.0
        val total = totalItens + totalCover
        val agora = System.currentTimeMillis()
        db.fecharPedido(pedidoId, total, agora, forma, recebido, troco)
        mesaId?.let { db.atualizarStatusMesa(it, StatusMesa.LIVRE, null) }
        refreshAll()
        db.getPedidoById(pedidoId)
    }

    suspend fun getItensDoPedidoSync(pedidoId: Int): List<ItemPedido> =
        withContext(Dispatchers.IO) { db.getItensDoPedido(pedidoId) }

    suspend fun pedirConta(pedidoId: Int, mesaId: Int?) = withContext(Dispatchers.IO) {
        db.atualizarStatusPedido(pedidoId, StatusPedido.CONTA_PEDIDA)
        mesaId?.let { db.atualizarStatusMesa(it, StatusMesa.CONTA_PEDIDA, pedidoId) }
        refreshAll()
    }

    private fun inicioDoDia(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
