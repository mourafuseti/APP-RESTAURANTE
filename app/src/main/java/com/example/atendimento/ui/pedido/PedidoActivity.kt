package com.example.atendimento.ui.pedido

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.ItemPedido
import com.example.atendimento.data.entity.Pedido
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.data.entity.StatusPedido
import com.example.atendimento.databinding.ActivityPedidoBinding
import com.example.atendimento.databinding.DialogAdicionarItemBinding
import com.example.atendimento.databinding.DialogCupomBinding
import com.example.atendimento.databinding.DialogPagamentoBinding
import com.example.atendimento.util.CupomUtils
import java.text.NumberFormat
import java.util.Locale

class PedidoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PEDIDO_ID = "pedido_id"
        const val EXTRA_MESA_ID = "mesa_id"
        const val EXTRA_MESA_NUMERO = "mesa_numero"
    }

    private lateinit var binding: ActivityPedidoBinding
    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    private val pedidoId by lazy { intent.getIntExtra(EXTRA_PEDIDO_ID, -1) }
    private val mesaId by lazy { intent.getIntExtra(EXTRA_MESA_ID, -1).takeIf { it != -1 } }
    private val mesaNumero by lazy { intent.getIntExtra(EXTRA_MESA_NUMERO, -1) }

    private val viewModel: PedidoViewModel by viewModels {
        PedidoViewModel.Factory((application as RestauranteApp).repository, pedidoId)
    }

    private lateinit var pedidoAdapter: PedidoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPedidoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        supportActionBar?.title = if (mesaNumero > 0) "Mesa $mesaNumero" else "Pedido"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        pedidoAdapter = PedidoAdapter(onRemover = { item ->
            AlertDialog.Builder(this)
                .setTitle("Remover item?")
                .setMessage("${item.quantidade}x ${item.nomeProduto}")
                .setPositiveButton("Remover") { _, _ -> viewModel.removerItem(item) }
                .setNegativeButton("Cancelar", null).show()
        })

        binding.rvItens.layoutManager = LinearLayoutManager(this)
        binding.rvItens.adapter = pedidoAdapter

        viewModel.itens.observe(this) { itens ->
            pedidoAdapter.submitList(itens)
            val total = viewModel.calcularTotal(itens, viewModel.pedido.value)
            binding.tvTotal.text = fmt.format(total)
        }

        viewModel.pedido.observe(this) { pedido ->
            if (pedido != null) {
                binding.tvGarcom.text = "Garçom: ${pedido.garcom.ifEmpty { "—" }}"
                if (pedido.cobrarCover) {
                    binding.tvCover.text = "Cover: ${pedido.qtdeCover} × ${fmt.format(pedido.valorCover)} = ${fmt.format(pedido.qtdeCover * pedido.valorCover)}"
                } else {
                    binding.tvCover.text = "Sem cover"
                }
                val podeEditar = pedido.status == StatusPedido.ABERTO || pedido.status == StatusPedido.EM_PREPARO
                binding.btnAdicionarItem.isEnabled = podeEditar
                if (pedido.status == StatusPedido.CONTA_PEDIDA) {
                    binding.btnPedirConta.text = "Fechar Conta"
                }
            }
        }

        binding.btnAdicionarItem.setOnClickListener { dialogSelecionarProduto() }
        binding.btnPedirConta.setOnClickListener { pedirOuFecharConta() }
    }

    private fun dialogSelecionarProduto() {
        val dialogBinding = DialogAdicionarItemBinding.inflate(layoutInflater)
        val selecionarAdapter = SelecionarProdutoAdapter { produto ->
            dialogSelecionadoProduto(produto)
        }
        dialogBinding.rvProdutos.layoutManager = LinearLayoutManager(this)
        dialogBinding.rvProdutos.adapter = selecionarAdapter

        val categorias = mutableListOf("Todos")
        val dialog = AlertDialog.Builder(this)
            .setTitle("Selecionar Produto")
            .setView(dialogBinding.root)
            .setNegativeButton("Fechar", null)
            .create()

        viewModel.produtos.observe(this) { produtos ->
            selecionarAdapter.submitList(produtos)
        }
        viewModel.categorias.observe(this) { cats ->
            categorias.clear()
            categorias.add("Todos")
            categorias.addAll(cats.map { it.nome })
        }

        dialogBinding.etBusca.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().lowercase()
                val filtrado = (viewModel.produtos.value ?: emptyList())
                    .filter { it.nome.lowercase().contains(query) }
                selecionarAdapter.submitList(filtrado)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        dialog.show()
    }

    private fun dialogSelecionadoProduto(produto: Produto) {
        val dialogBinding = DialogAdicionarItemBinding.inflate(layoutInflater)
        val etQtd = android.widget.EditText(this).apply {
            hint = "Quantidade"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText("1")
        }
        val etObs = android.widget.EditText(this).apply { hint = "Observação (opcional)" }
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(android.widget.TextView(this@PedidoActivity).apply { text = produto.nome })
            addView(android.widget.TextView(this@PedidoActivity).apply { text = fmt.format(produto.preco) })
            addView(etQtd)
            addView(etObs)
        }
        AlertDialog.Builder(this)
            .setTitle("Adicionar Item")
            .setView(layout)
            .setPositiveButton("Adicionar") { _, _ ->
                val qtd = etQtd.text.toString().toIntOrNull() ?: 1
                val obs = etObs.text.toString().trim()
                viewModel.adicionarItem(produto, qtd, obs)
                Toast.makeText(this, "${qtd}x ${produto.nome} adicionado", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun pedirOuFecharConta() {
        val pedido = viewModel.pedido.value ?: return
        if (pedido.status == StatusPedido.CONTA_PEDIDA || pedido.status == StatusPedido.ABERTO || pedido.status == StatusPedido.EM_PREPARO) {
            val itens = viewModel.itens.value ?: emptyList()
            val total = viewModel.calcularTotal(itens, pedido)
            dialogPagamento(total, pedido)
        } else {
            AlertDialog.Builder(this)
                .setTitle("Pedir Conta?")
                .setMessage("A mesa ficará marcada como 'Conta Pedida'.")
                .setPositiveButton("Sim") { _, _ -> viewModel.pedirConta(mesaId) }
                .setNegativeButton("Não", null).show()
        }
    }

    private fun dialogPagamento(total: Double, pedido: Pedido) {
        val pb = DialogPagamentoBinding.inflate(layoutInflater)
        pb.tvTotalPagar.text = "Total: ${fmt.format(total)}"

        fun atualizarVisibilidade() {
            val dinheiro = pb.rgFormaPagamento.checkedRadioButtonId in listOf(pb.rbDinheiro.id, pb.rbMisto.id)
            pb.layoutValorRecebido.visibility = if (dinheiro) android.view.View.VISIBLE else android.view.View.GONE
            pb.tvTroco.text = ""
        }
        atualizarVisibilidade()
        pb.rgFormaPagamento.setOnCheckedChangeListener { _, _ -> atualizarVisibilidade() }

        pb.etValorRecebido.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {
                val recebido = s.toString().replace(",", ".").toDoubleOrNull() ?: 0.0
                val troco = recebido - total
                pb.tvTroco.text = if (troco >= 0) "Troco: ${fmt.format(troco)}" else "⚠ Valor insuficiente"
                pb.tvTroco.setTextColor(getColor(if (troco >= 0) android.R.color.holo_green_dark else android.R.color.holo_red_dark))
            }
        })

        val formas = mapOf(
            pb.rbDinheiro.id to "Dinheiro", pb.rbPix.id to "PIX",
            pb.rbCredito.id to "Crédito", pb.rbDebito.id to "Débito",
            pb.rbVoucher.id to "Voucher", pb.rbMisto.id to "Misto"
        )

        AlertDialog.Builder(this)
            .setTitle("Fechar Conta — ${fmt.format(total)}")
            .setView(pb.root)
            .setPositiveButton("Confirmar") { _, _ ->
                val forma = formas[pb.rgFormaPagamento.checkedRadioButtonId] ?: "Dinheiro"
                val recebido = pb.etValorRecebido.text.toString().replace(",", ".").toDoubleOrNull() ?: total
                val troco = if (forma == "Dinheiro" || forma == "Misto") maxOf(0.0, recebido - total) else 0.0
                val valorRecFinal = if (forma == "Dinheiro" || forma == "Misto") recebido else total
                viewModel.fecharConta(mesaId, forma, valorRecFinal, troco) { pedidoFechado, itens ->
                    mostrarCupom(pedidoFechado, itens)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    fun mostrarCupom(pedido: Pedido, itens: List<ItemPedido>, sairAoFechar: Boolean = true) {
        val cb = DialogCupomBinding.inflate(layoutInflater)
        val texto = CupomUtils.gerar(pedido, itens)
        cb.tvCupom.text = texto

        val dialog = AlertDialog.Builder(this)
            .setTitle("Cupom #${pedido.id}")
            .setView(cb.root)
            .setPositiveButton("Fechar") { _, _ -> if (sairAoFechar) finish() }
            .create()

        cb.btnCompartilhar.setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, texto)
                putExtra(Intent.EXTRA_SUBJECT, "Cupom Mesa ${pedido.mesaNumero ?: "Balcão"}")
            }
            startActivity(Intent.createChooser(intent, "Imprimir / Compartilhar"))
        }

        dialog.show()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
