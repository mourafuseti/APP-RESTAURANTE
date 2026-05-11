package com.example.atendimento.ui.cardapio

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.Categoria
import com.example.atendimento.data.entity.Produto
import com.example.atendimento.databinding.DialogNovoProdutoBinding
import com.example.atendimento.databinding.FragmentCardapioBinding
import com.google.android.material.chip.Chip

class CardapioFragment : Fragment() {

    private var _binding: FragmentCardapioBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CardapioViewModel by viewModels {
        CardapioViewModel.Factory((requireActivity().application as RestauranteApp).repository)
    }

    private lateinit var produtoAdapter: ProdutoAdapter
    private var categoriasList: List<Categoria> = emptyList()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentCardapioBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        produtoAdapter = ProdutoAdapter(
            onEditar = { produto -> dialogNovoProduto(produto) },
            onToggle = { produto -> viewModel.toggleDisponibilidade(produto) },
            onExcluir = { produto ->
                AlertDialog.Builder(requireContext())
                    .setTitle("Excluir ${produto.nome}?")
                    .setPositiveButton("Excluir") { _, _ -> viewModel.excluirProduto(produto) }
                    .setNegativeButton("Cancelar", null).show()
            }
        )
        binding.rvProdutos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProdutos.adapter = produtoAdapter

        viewModel.categorias.observe(viewLifecycleOwner) { cats ->
            categoriasList = cats
            popularChips(cats)
        }

        viewModel.produtosFiltrados.observe(viewLifecycleOwner) { produtoAdapter.submitList(it) }

        binding.btnNovoProduto.setOnClickListener { dialogNovoProduto(null) }
        binding.btnNovaCategoria.setOnClickListener { dialogNovaCategoria() }
    }

    private fun popularChips(cats: List<Categoria>) {
        val group = binding.chipGroupCategorias
        val currentCheckedId = group.checkedChipId
        group.removeAllViews()

        val chipTodas = Chip(requireContext()).apply {
            id = View.generateViewId()
            text = "Todas"
            isCheckable = true
            isChecked = currentCheckedId == View.NO_ID || currentCheckedId == -1
        }
        chipTodas.setOnCheckedChangeListener { _, checked ->
            if (checked) viewModel.filtrarCategoria(null)
        }
        group.addView(chipTodas)

        cats.forEachIndexed { _, cat ->
            val chip = Chip(requireContext()).apply {
                id = View.generateViewId()
                text = "${cat.emoji} ${cat.nome}"
                isCheckable = true
            }
            chip.setOnCheckedChangeListener { _, checked ->
                if (checked) viewModel.filtrarCategoria(cat.id)
            }
            group.addView(chip)
        }

        if (group.checkedChipId == View.NO_ID) chipTodas.isChecked = true
    }

    private fun dialogNovoProduto(produtoExistente: Produto?) {
        val dialogBinding = DialogNovoProdutoBinding.inflate(layoutInflater)
        val cats = categoriasList
        val nomes = cats.map { "${it.emoji} ${it.nome}" }.toTypedArray()
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, nomes)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spinnerCategoria.adapter = spinnerAdapter

        produtoExistente?.let { p ->
            dialogBinding.etNome.setText(p.nome)
            dialogBinding.etPreco.setText(p.preco.toString())
            dialogBinding.etDescricao.setText(p.descricao)
            dialogBinding.etTempoPreparo.setText(p.tempoPreparoMin.toString())
            val catIdx = cats.indexOfFirst { it.id == p.categoriaId }
            if (catIdx >= 0) dialogBinding.spinnerCategoria.setSelection(catIdx)
        }

        AlertDialog.Builder(requireContext())
            .setTitle(if (produtoExistente == null) "Novo Produto" else "Editar Produto")
            .setView(dialogBinding.root)
            .setPositiveButton("Salvar") { _, _ ->
                val nome = dialogBinding.etNome.text.toString().trim()
                val preco = dialogBinding.etPreco.text.toString().toDoubleOrNull()
                if (nome.isEmpty() || preco == null) {
                    Toast.makeText(requireContext(), "Preencha nome e preço", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val catIdx = dialogBinding.spinnerCategoria.selectedItemPosition
                val catId = if (cats.isEmpty() || catIdx < 0) null else cats[catIdx].id
                val produto = Produto(
                    id = produtoExistente?.id ?: 0,
                    nome = nome,
                    preco = preco,
                    categoriaId = catId,
                    descricao = dialogBinding.etDescricao.text.toString().trim(),
                    tempoPreparoMin = dialogBinding.etTempoPreparo.text.toString().toIntOrNull() ?: 0
                )
                viewModel.salvarProduto(produto)
            }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun dialogNovaCategoria() {
        val et = android.widget.EditText(requireContext()).apply { hint = "Nome da categoria" }
        val etEmoji = android.widget.EditText(requireContext()).apply { hint = "Emoji (ex: 🍔)"; setText("🍽️") }
        val layout = android.widget.LinearLayout(requireContext()).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 16, 48, 0)
            addView(et)
            addView(etEmoji)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Nova Categoria")
            .setView(layout)
            .setPositiveButton("Criar") { _, _ ->
                val nome = et.text.toString().trim()
                if (nome.isEmpty()) return@setPositiveButton
                viewModel.salvarCategoria(Categoria(nome = nome, emoji = etEmoji.text.toString().trim()))
            }
            .setNegativeButton("Cancelar", null).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
