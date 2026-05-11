package com.example.atendimento.ui.pdv

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.Categoria
import com.example.atendimento.databinding.DialogPagamentoBinding
import com.example.atendimento.databinding.FragmentPdvBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.Locale

class PdvFragment : Fragment() {

    private var _binding: FragmentPdvBinding? = null
    private val binding get() = _binding!!
    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    private val viewModel: PdvViewModel by viewModels {
        PdvViewModel.Factory((requireActivity().application as RestauranteApp).repository)
    }

    private lateinit var produtoAdapter: PdvProdutoAdapter
    private lateinit var carrinhoAdapter: CarrinhoAdapter
    private var categoriasList: List<Categoria> = emptyList()
    private var catSelecionadaId: Int? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentPdvBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        produtoAdapter = PdvProdutoAdapter { produto ->
            viewModel.adicionarAoCarrinho(produto)
        }
        binding.rvProdutos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProdutos.adapter = produtoAdapter

        carrinhoAdapter = CarrinhoAdapter(
            onAumentar = { viewModel.aumentarQuantidade(it) },
            onDiminuir = { viewModel.diminuirQuantidade(it) },
            onRemover  = { viewModel.removerDoCarrinho(it) }
        )
        binding.rvCarrinho.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCarrinho.adapter = carrinhoAdapter

        viewModel.categorias.observe(viewLifecycleOwner) { cats ->
            categoriasList = cats
        }

        viewModel.produtosFiltrados.observe(viewLifecycleOwner) { produtos ->
            produtoAdapter.submitList(produtos)
            binding.tvTotalItens.text = "${produtos.size} itens"
        }

        viewModel.carrinho.observe(viewLifecycleOwner) { carrinho ->
            carrinhoAdapter.submitList(carrinho.toList())
            produtoAdapter.atualizarCarrinho(carrinho)
            val total = carrinho.sumOf { it.quantidade }
            binding.tvQtdeItens.text = if (total > 0) "$total itens" else "vazio"
        }

        viewModel.totalCarrinho.observe(viewLifecycleOwner) {
            binding.tvTotal.text = fmt.format(it)
        }

        binding.btnEscolherCategoria.setOnClickListener { mostrarCategoriasBottomSheet() }
        binding.btnFinalizar.setOnClickListener { dialogFinalizar() }
        binding.btnLimpar.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Limpar carrinho?")
                .setPositiveButton("Sim") { _, _ -> viewModel.limparCarrinho() }
                .setNegativeButton("Não", null).show()
        }
    }

    private fun mostrarCategoriasBottomSheet() {
        val sheet = BottomSheetDialog(requireContext())
        val container = android.widget.ScrollView(requireContext())
        val ll = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(24, 16, 24, 32)
        }

        fun addBotao(catId: Int?, texto: String, selecionada: Boolean) {
            val btn = MaterialButton(
                requireContext(), null,
                if (selecionada) com.google.android.material.R.attr.materialButtonStyle
                else com.google.android.material.R.attr.materialButtonOutlinedStyle
            ).apply {
                text = texto
                textSize = 14f
                isAllCaps = false
                val lp = ViewGroup.MarginLayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
                )
                lp.setMargins(0, 4, 0, 4)
                layoutParams = lp
            }
            btn.setOnClickListener {
                catSelecionadaId = catId
                viewModel.filtrarCategoria(catId)
                val label = if (catId == null) "Todas ▼" else "$texto ▼"
                binding.btnEscolherCategoria.text = label
                sheet.dismiss()
            }
            ll.addView(btn)
        }

        val titulo = android.widget.TextView(requireContext()).apply {
            text = "Escolher Categoria"
            textSize = 16f
            setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 16)
        }
        ll.addView(titulo)

        addBotao(null, "Todas as categorias", catSelecionadaId == null)
        categoriasList.forEach { cat ->
            addBotao(cat.id, "${cat.emoji} ${cat.nome}", catSelecionadaId == cat.id)
        }

        container.addView(ll)
        sheet.setContentView(container)
        sheet.show()
    }

    private fun dialogFinalizar() {
        val carrinho = viewModel.carrinho.value ?: return
        if (carrinho.isEmpty()) {
            Toast.makeText(requireContext(), "Carrinho vazio", Toast.LENGTH_SHORT).show()
            return
        }
        val total = viewModel.totalCarrinho.value ?: 0.0
        val nomeCliente = binding.etNomeCliente.text.toString().trim()

        val pb = DialogPagamentoBinding.inflate(layoutInflater)
        pb.tvTotalPagar.text = "Total: ${fmt.format(total)}"

        fun atualizarVisibilidade() {
            val dinheiro = pb.rgFormaPagamento.checkedRadioButtonId in listOf(pb.rbDinheiro.id, pb.rbMisto.id)
            pb.layoutValorRecebido.visibility = if (dinheiro) View.VISIBLE else View.GONE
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
            }
        })

        val formas = mapOf(
            pb.rbDinheiro.id to "Dinheiro", pb.rbPix.id to "PIX",
            pb.rbCredito.id to "Crédito", pb.rbDebito.id to "Débito",
            pb.rbVoucher.id to "Voucher", pb.rbMisto.id to "Misto"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Finalizar — ${fmt.format(total)}")
            .setView(pb.root)
            .setPositiveButton("Confirmar") { _, _ ->
                val forma = formas[pb.rgFormaPagamento.checkedRadioButtonId] ?: "Dinheiro"
                val recebido = pb.etValorRecebido.text.toString().replace(",", ".").toDoubleOrNull() ?: total
                viewModel.finalizarVenda(nomeCliente, forma, recebido) { t ->
                    binding.etNomeCliente.setText("")
                    Toast.makeText(requireContext(), "Venda: ${fmt.format(t)}", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Cancelar", null).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
