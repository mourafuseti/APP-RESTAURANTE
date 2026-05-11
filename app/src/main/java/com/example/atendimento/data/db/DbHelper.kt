package com.example.atendimento.data.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.atendimento.data.entity.*

class DbHelper(context: Context) : SQLiteOpenHelper(context, "restaurante.db", null, 2) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""CREATE TABLE mesas (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            numero INTEGER NOT NULL,
            capacidade INTEGER NOT NULL DEFAULT 4,
            status TEXT NOT NULL DEFAULT 'LIVRE',
            garcom TEXT NOT NULL DEFAULT '',
            pedido_aberto_id INTEGER
        )""")
        db.execSQL("""CREATE TABLE categorias (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            nome TEXT NOT NULL,
            emoji TEXT NOT NULL DEFAULT '🍽️',
            ordem INTEGER NOT NULL DEFAULT 0
        )""")
        db.execSQL("""CREATE TABLE produtos (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            nome TEXT NOT NULL,
            categoria_id INTEGER,
            preco REAL NOT NULL,
            descricao TEXT NOT NULL DEFAULT '',
            disponivel INTEGER NOT NULL DEFAULT 1,
            tempo_preparo INTEGER NOT NULL DEFAULT 0
        )""")
        db.execSQL("""CREATE TABLE pedidos (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            mesa_id INTEGER,
            mesa_numero INTEGER,
            tipo TEXT NOT NULL DEFAULT 'MESA',
            status TEXT NOT NULL DEFAULT 'ABERTO',
            garcom TEXT NOT NULL DEFAULT '',
            cobrar_cover INTEGER NOT NULL DEFAULT 0,
            qtde_cover INTEGER NOT NULL DEFAULT 0,
            valor_cover REAL NOT NULL DEFAULT 5.0,
            nome_cliente TEXT NOT NULL DEFAULT '',
            observacao TEXT NOT NULL DEFAULT '',
            data_abertura INTEGER NOT NULL,
            data_fechamento INTEGER,
            total_pago REAL,
            forma_pagamento TEXT NOT NULL DEFAULT '',
            valor_recebido REAL NOT NULL DEFAULT 0,
            troco REAL NOT NULL DEFAULT 0
        )""")
        db.execSQL("""CREATE TABLE itens_pedido (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            pedido_id INTEGER NOT NULL,
            produto_id INTEGER NOT NULL,
            nome_produto TEXT NOT NULL,
            quantidade INTEGER NOT NULL,
            preco_unitario REAL NOT NULL,
            observacao TEXT NOT NULL DEFAULT '',
            status TEXT NOT NULL DEFAULT 'PENDENTE',
            data_hora INTEGER NOT NULL
        )""")
        popularDadosIniciais(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE pedidos ADD COLUMN forma_pagamento TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE pedidos ADD COLUMN valor_recebido REAL NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE pedidos ADD COLUMN troco REAL NOT NULL DEFAULT 0")
        }
    }

    // ─── Mesas ────────────────────────────────────────────────────────────────

    fun getAllMesas(): List<Mesa> {
        val list = mutableListOf<Mesa>()
        readableDatabase.rawQuery("SELECT * FROM mesas ORDER BY numero ASC", null).use { c ->
            while (c.moveToNext()) list.add(c.toMesa())
        }
        return list
    }

    fun insertMesa(mesa: Mesa): Long = writableDatabase.insert("mesas", null, mesa.toValues())

    fun updateMesa(mesa: Mesa) = writableDatabase.update(
        "mesas", mesa.toValues(), "id=?", arrayOf(mesa.id.toString())
    )

    fun deleteMesa(id: Int) = writableDatabase.delete("mesas", "id=?", arrayOf(id.toString()))

    fun atualizarStatusMesa(mesaId: Int, status: StatusMesa, pedidoId: Int?) {
        val cv = ContentValues().apply {
            put("status", status.name)
            if (pedidoId != null) put("pedido_aberto_id", pedidoId) else putNull("pedido_aberto_id")
        }
        writableDatabase.update("mesas", cv, "id=?", arrayOf(mesaId.toString()))
    }

    // ─── Categorias ───────────────────────────────────────────────────────────

    fun getAllCategorias(): List<Categoria> {
        val list = mutableListOf<Categoria>()
        readableDatabase.rawQuery("SELECT * FROM categorias ORDER BY ordem ASC, nome ASC", null).use { c ->
            while (c.moveToNext()) list.add(c.toCategoria())
        }
        return list
    }

    fun insertCategoria(cat: Categoria): Long = writableDatabase.insert("categorias", null, cat.toValues())
    fun updateCategoria(cat: Categoria) = writableDatabase.update("categorias", cat.toValues(), "id=?", arrayOf(cat.id.toString()))
    fun deleteCategoria(id: Int) = writableDatabase.delete("categorias", "id=?", arrayOf(id.toString()))

    // ─── Produtos ─────────────────────────────────────────────────────────────

    fun getAllProdutos(): List<Produto> {
        val list = mutableListOf<Produto>()
        readableDatabase.rawQuery("SELECT * FROM produtos ORDER BY nome ASC", null).use { c ->
            while (c.moveToNext()) list.add(c.toProduto())
        }
        return list
    }

    fun getProdutosDisponiveis(): List<Produto> {
        val list = mutableListOf<Produto>()
        readableDatabase.rawQuery("SELECT * FROM produtos WHERE disponivel=1 ORDER BY nome ASC", null).use { c ->
            while (c.moveToNext()) list.add(c.toProduto())
        }
        return list
    }

    fun insertProduto(p: Produto): Long = writableDatabase.insert("produtos", null, p.toValues())
    fun updateProduto(p: Produto) = writableDatabase.update("produtos", p.toValues(), "id=?", arrayOf(p.id.toString()))
    fun deleteProduto(id: Int) = writableDatabase.delete("produtos", "id=?", arrayOf(id.toString()))

    // ─── Pedidos ──────────────────────────────────────────────────────────────

    fun getPedidosAtivos(): List<Pedido> {
        val list = mutableListOf<Pedido>()
        readableDatabase.rawQuery(
            "SELECT * FROM pedidos WHERE status NOT IN ('FECHADO','CANCELADO') ORDER BY data_abertura DESC", null
        ).use { c -> while (c.moveToNext()) list.add(c.toPedido()) }
        return list
    }

    fun getPedidoById(id: Int): Pedido? {
        readableDatabase.rawQuery("SELECT * FROM pedidos WHERE id=?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) return c.toPedido()
        }
        return null
    }

    fun getPedidosPorPeriodo(inicio: Long, fim: Long): List<Pedido> {
        val list = mutableListOf<Pedido>()
        readableDatabase.rawQuery(
            "SELECT * FROM pedidos WHERE data_abertura>=? AND data_abertura<=? ORDER BY data_abertura DESC",
            arrayOf(inicio.toString(), fim.toString())
        ).use { c -> while (c.moveToNext()) list.add(c.toPedido()) }
        return list
    }

    fun countPedidosAtivos(): Int {
        readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM pedidos WHERE status NOT IN ('FECHADO','CANCELADO')", null
        ).use { c -> if (c.moveToFirst()) return c.getInt(0) }
        return 0
    }

    fun totalDia(inicioDia: Long): Double {
        readableDatabase.rawQuery(
            "SELECT COALESCE(SUM(total_pago),0) FROM pedidos WHERE status='FECHADO' AND data_fechamento>=?",
            arrayOf(inicioDia.toString())
        ).use { c -> if (c.moveToFirst()) return c.getDouble(0) }
        return 0.0
    }

    fun insertPedido(p: Pedido): Long = writableDatabase.insert("pedidos", null, p.toValues())

    fun updatePedido(p: Pedido) = writableDatabase.update("pedidos", p.toValues(), "id=?", arrayOf(p.id.toString()))

    fun atualizarStatusPedido(id: Int, status: StatusPedido) {
        writableDatabase.update("pedidos", ContentValues().apply { put("status", status.name) }, "id=?", arrayOf(id.toString()))
    }

    fun fecharPedido(id: Int, total: Double, dataHora: Long, forma: String, recebido: Double, troco: Double) {
        val cv = ContentValues().apply {
            put("status", StatusPedido.FECHADO.name)
            put("total_pago", total)
            put("data_fechamento", dataHora)
            put("forma_pagamento", forma)
            put("valor_recebido", recebido)
            put("troco", troco)
        }
        writableDatabase.update("pedidos", cv, "id=?", arrayOf(id.toString()))
    }

    // ─── Itens ────────────────────────────────────────────────────────────────

    fun getItensDoPedido(pedidoId: Int): List<ItemPedido> {
        val list = mutableListOf<ItemPedido>()
        readableDatabase.rawQuery(
            "SELECT * FROM itens_pedido WHERE pedido_id=? ORDER BY data_hora ASC", arrayOf(pedidoId.toString())
        ).use { c -> while (c.moveToNext()) list.add(c.toItemPedido()) }
        return list
    }

    fun getItensCozinha(): List<ItemPedido> {
        val list = mutableListOf<ItemPedido>()
        readableDatabase.rawQuery(
            "SELECT * FROM itens_pedido WHERE status IN ('PENDENTE','EM_PREPARO') ORDER BY data_hora ASC", null
        ).use { c -> while (c.moveToNext()) list.add(c.toItemPedido()) }
        return list
    }

    fun insertItem(item: ItemPedido): Long = writableDatabase.insert("itens_pedido", null, item.toValues())
    fun updateItem(item: ItemPedido) = writableDatabase.update("itens_pedido", item.toValues(), "id=?", arrayOf(item.id.toString()))
    fun deleteItem(id: Int) = writableDatabase.delete("itens_pedido", "id=?", arrayOf(id.toString()))
    fun atualizarStatusItem(id: Int, status: StatusItem) {
        writableDatabase.update("itens_pedido", ContentValues().apply { put("status", status.name) }, "id=?", arrayOf(id.toString()))
    }

    // ─── Cursor extensions ────────────────────────────────────────────────────

    private fun Cursor.toMesa() = Mesa(
        id = getInt(ci("id")),
        numero = getInt(ci("numero")),
        capacidade = getInt(ci("capacidade")),
        status = StatusMesa.valueOf(getString(ci("status"))),
        garcom = getString(ci("garcom")) ?: "",
        pedidoAbertoId = if (isNull(ci("pedido_aberto_id"))) null else getInt(ci("pedido_aberto_id"))
    )

    private fun Cursor.toCategoria() = Categoria(
        id = getInt(ci("id")),
        nome = getString(ci("nome")),
        emoji = getString(ci("emoji")) ?: "🍽️",
        ordem = getInt(ci("ordem"))
    )

    private fun Cursor.toProduto() = Produto(
        id = getInt(ci("id")),
        nome = getString(ci("nome")),
        categoriaId = if (isNull(ci("categoria_id"))) null else getInt(ci("categoria_id")),
        preco = getDouble(ci("preco")),
        descricao = getString(ci("descricao")) ?: "",
        disponivel = getInt(ci("disponivel")) == 1,
        tempoPreparoMin = getInt(ci("tempo_preparo"))
    )

    private fun Cursor.toPedido() = Pedido(
        id = getInt(ci("id")),
        mesaId = if (isNull(ci("mesa_id"))) null else getInt(ci("mesa_id")),
        mesaNumero = if (isNull(ci("mesa_numero"))) null else getInt(ci("mesa_numero")),
        tipo = TipoPedido.valueOf(getString(ci("tipo"))),
        status = StatusPedido.valueOf(getString(ci("status"))),
        garcom = getString(ci("garcom")) ?: "",
        cobrarCover = getInt(ci("cobrar_cover")) == 1,
        qtdeCover = getInt(ci("qtde_cover")),
        valorCover = getDouble(ci("valor_cover")),
        nomeCliente = getString(ci("nome_cliente")) ?: "",
        observacaoGeral = getString(ci("observacao")) ?: "",
        dataHoraAbertura = getLong(ci("data_abertura")),
        dataHoraFechamento = if (isNull(ci("data_fechamento"))) null else getLong(ci("data_fechamento")),
        totalPago = if (isNull(ci("total_pago"))) null else getDouble(ci("total_pago")),
        formaPagamento = getString(ci("forma_pagamento")) ?: "",
        valorRecebido = getDouble(ci("valor_recebido")),
        troco = getDouble(ci("troco"))
    )

    private fun Cursor.toItemPedido() = ItemPedido(
        id = getInt(ci("id")),
        pedidoId = getInt(ci("pedido_id")),
        produtoId = getInt(ci("produto_id")),
        nomeProduto = getString(ci("nome_produto")),
        quantidade = getInt(ci("quantidade")),
        precoUnitario = getDouble(ci("preco_unitario")),
        observacao = getString(ci("observacao")) ?: "",
        status = StatusItem.valueOf(getString(ci("status"))),
        dataHora = getLong(ci("data_hora"))
    )

    private fun Cursor.ci(col: String) = getColumnIndexOrThrow(col)

    // ─── ContentValues extensions ─────────────────────────────────────────────

    private fun Mesa.toValues() = ContentValues().apply {
        put("numero", numero); put("capacidade", capacidade)
        put("status", status.name); put("garcom", garcom)
        if (pedidoAbertoId != null) put("pedido_aberto_id", pedidoAbertoId) else putNull("pedido_aberto_id")
    }

    private fun Categoria.toValues() = ContentValues().apply {
        put("nome", nome); put("emoji", emoji); put("ordem", ordem)
    }

    private fun Produto.toValues() = ContentValues().apply {
        put("nome", nome); if (categoriaId != null) put("categoria_id", categoriaId) else putNull("categoria_id")
        put("preco", preco); put("descricao", descricao)
        put("disponivel", if (disponivel) 1 else 0); put("tempo_preparo", tempoPreparoMin)
    }

    private fun Pedido.toValues() = ContentValues().apply {
        if (mesaId != null) put("mesa_id", mesaId) else putNull("mesa_id")
        if (mesaNumero != null) put("mesa_numero", mesaNumero) else putNull("mesa_numero")
        put("tipo", tipo.name); put("status", status.name); put("garcom", garcom)
        put("cobrar_cover", if (cobrarCover) 1 else 0); put("qtde_cover", qtdeCover)
        put("valor_cover", valorCover); put("nome_cliente", nomeCliente)
        put("observacao", observacaoGeral); put("data_abertura", dataHoraAbertura)
        if (dataHoraFechamento != null) put("data_fechamento", dataHoraFechamento) else putNull("data_fechamento")
        if (totalPago != null) put("total_pago", totalPago) else putNull("total_pago")
        put("forma_pagamento", formaPagamento)
        put("valor_recebido", valorRecebido)
        put("troco", troco)
    }

    private fun ItemPedido.toValues() = ContentValues().apply {
        put("pedido_id", pedidoId); put("produto_id", produtoId)
        put("nome_produto", nomeProduto); put("quantidade", quantidade)
        put("preco_unitario", precoUnitario); put("observacao", observacao)
        put("status", status.name); put("data_hora", dataHora)
    }

    // ─── Dados iniciais ───────────────────────────────────────────────────────

    private fun popularDadosIniciais(db: SQLiteDatabase) {
        for (i in 1..10) {
            val cv = ContentValues().apply {
                put("numero", i); put("capacidade", if (i <= 6) 4 else 6)
                put("status", "LIVRE"); put("garcom", "")
            }
            db.insert("mesas", null, cv)
        }
        val cats = listOf(
            Triple("Bebidas", "🍺", 1), Triple("Entradas", "🥗", 2),
            Triple("Pratos", "🍽️", 3), Triple("Lanches", "🍔", 4),
            Triple("Pizzas", "🍕", 5), Triple("Sobremesas", "🍰", 6),
            Triple("Porções", "🍗", 7)
        )
        val catIds = mutableMapOf<String, Long>()
        cats.forEach { (nome, emoji, ordem) ->
            val cv = ContentValues().apply { put("nome", nome); put("emoji", emoji); put("ordem", ordem) }
            catIds[nome] = db.insert("categorias", null, cv)
        }
        fun prod(nome: String, cat: String, preco: Double, tempo: Int = 0) {
            val cv = ContentValues().apply {
                put("nome", nome); put("categoria_id", catIds[cat]); put("preco", preco)
                put("descricao", ""); put("disponivel", 1); put("tempo_preparo", tempo)
            }
            db.insert("produtos", null, cv)
        }
        prod("Cerveja 600ml", "Bebidas", 12.0); prod("Coca-Cola Lata", "Bebidas", 7.0)
        prod("Água Mineral", "Bebidas", 4.0); prod("Suco Natural", "Bebidas", 10.0)
        prod("Caipirinha", "Bebidas", 18.0); prod("Pão de Alho", "Entradas", 15.0)
        prod("Caldo de Feijão", "Entradas", 12.0)
        prod("Frango Grelhado", "Pratos", 35.0, 20); prod("Picanha na Brasa", "Pratos", 65.0, 25)
        prod("Filé de Peixe", "Pratos", 45.0, 20); prod("X-Burguer", "Lanches", 22.0, 12)
        prod("X-Bacon", "Lanches", 27.0, 12); prod("Pizza Margherita", "Pizzas", 50.0, 30)
        prod("Pizza Calabresa", "Pizzas", 55.0, 30); prod("Pudim", "Sobremesas", 12.0)
        prod("Porção de Fritas", "Porções", 25.0, 15); prod("Porção de Asas", "Porções", 42.0, 25)
    }
}
