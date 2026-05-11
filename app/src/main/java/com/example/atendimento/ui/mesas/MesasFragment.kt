package com.example.atendimento.ui.mesas

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.Mesa
import com.example.atendimento.data.entity.StatusMesa
import com.example.atendimento.databinding.DialogAbrirMesaBinding
import com.example.atendimento.databinding.FragmentMesasBinding
import com.example.atendimento.ui.pedido.PedidoActivity

class MesasFragment : Fragment() {

    private var _binding: FragmentMesasBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MesasViewModel by viewModels {
        MesasViewModel.Factory((requireActivity().application as RestauranteApp).repository)
    }

    private lateinit var adapter: MesaAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentMesasBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = MesaAdapter(onClick = ::onMesaClick, onLongClick = ::onMesaLongClick)
        binding.rvMesas.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvMesas.adapter = adapter

        viewModel.mesas.observe(viewLifecycleOwner) { adapter.submitList(it) }

        binding.fabAdicionarMesa.setOnClickListener { dialogAdicionarMesa() }
    }

    private fun onMesaClick(mesa: Mesa) {
        when (mesa.status) {
            StatusMesa.LIVRE -> dialogAbrirMesa(mesa)
            StatusMesa.OCUPADA, StatusMesa.CONTA_PEDIDA -> {
                val pedidoId = mesa.pedidoAbertoId ?: run {
                    Toast.makeText(requireContext(), "Pedido não encontrado", Toast.LENGTH_SHORT).show()
                    return
                }
                abrirPedido(pedidoId, mesa.id, mesa.numero)
            }
            StatusMesa.RESERVADA -> {
                AlertDialog.Builder(requireContext())
                    .setTitle("Mesa ${mesa.numero} - Reservada")
                    .setMessage("O que deseja fazer?")
                    .setPositiveButton("Abrir Mesa") { _, _ -> dialogAbrirMesa(mesa) }
                    .setNegativeButton("Liberar Reserva") { _, _ -> viewModel.liberarMesa(mesa) }
                    .setNeutralButton("Cancelar", null)
                    .show()
            }
        }
    }

    private fun onMesaLongClick(mesa: Mesa) {
        val opcoes = when (mesa.status) {
            StatusMesa.LIVRE -> arrayOf("Reservar Mesa", "Adicionar Mesa", "Excluir Mesa")
            StatusMesa.OCUPADA, StatusMesa.CONTA_PEDIDA -> arrayOf("Ver Pedido", "Liberar Mesa (Forçar)")
            StatusMesa.RESERVADA -> arrayOf("Abrir Mesa", "Liberar Reserva", "Excluir Mesa")
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Mesa ${mesa.numero}")
            .setItems(opcoes) { _, which ->
                when (mesa.status) {
                    StatusMesa.LIVRE -> when (which) {
                        0 -> viewModel.reservarMesa(mesa)
                        1 -> dialogAdicionarMesa()
                        2 -> confirmarExcluir(mesa)
                    }
                    StatusMesa.OCUPADA, StatusMesa.CONTA_PEDIDA -> when (which) {
                        0 -> onMesaClick(mesa)
                        1 -> confirmarLiberarForca(mesa)
                    }
                    StatusMesa.RESERVADA -> when (which) {
                        0 -> dialogAbrirMesa(mesa)
                        1 -> viewModel.liberarMesa(mesa)
                        2 -> confirmarExcluir(mesa)
                    }
                }
            }.show()
    }

    private fun dialogAbrirMesa(mesa: Mesa) {
        val dialogBinding = DialogAbrirMesaBinding.inflate(layoutInflater)
        val config = (requireActivity().application as RestauranteApp).config
        val garcons = config.listaGarcons

        if (garcons.isNotEmpty()) {
            val opcoes = garcons + "Outro (digitar)..."
            dialogBinding.spinnerGarcom.visibility = View.VISIBLE
            dialogBinding.tvLabelGarcom.visibility = View.VISIBLE
            val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, opcoes)
            spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            dialogBinding.spinnerGarcom.adapter = spinnerAdapter

            val defaultIdx = garcons.indexOf(config.garcomPadrao)
            if (defaultIdx >= 0) dialogBinding.spinnerGarcom.setSelection(defaultIdx)

            dialogBinding.layoutEtGarcom.visibility = View.GONE
            dialogBinding.spinnerGarcom.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, v: View?, pos: Int, id: Long) {
                    dialogBinding.layoutEtGarcom.visibility =
                        if (pos == opcoes.lastIndex) View.VISIBLE else View.GONE
                }
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }
        } else {
            val padrao = config.garcomPadrao
            if (padrao.isNotEmpty()) dialogBinding.etGarcom.setText(padrao)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Abrir Mesa ${mesa.numero}")
            .setView(dialogBinding.root)
            .setPositiveButton("Abrir") { _, _ ->
                val garcom = if (garcons.isNotEmpty()) {
                    val pos = dialogBinding.spinnerGarcom.selectedItemPosition
                    if (pos < garcons.size) garcons[pos]
                    else dialogBinding.etGarcom.text.toString().trim()
                } else {
                    dialogBinding.etGarcom.text.toString().trim()
                }
                val cobrarCover = dialogBinding.switchCover.isChecked
                val qtdeCover = dialogBinding.etQtdeCover.text.toString().toIntOrNull() ?: 0
                val valorCover = dialogBinding.etValorCover.text.toString().toDoubleOrNull() ?: 5.0
                viewModel.abrirMesa(mesa, garcom, cobrarCover, qtdeCover, valorCover) { pedidoId ->
                    abrirPedido(pedidoId, mesa.id, mesa.numero)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun dialogAdicionarMesa() {
        val et = android.widget.EditText(requireContext()).apply { hint = "Número da mesa" }
        AlertDialog.Builder(requireContext())
            .setTitle("Nova Mesa")
            .setView(et)
            .setPositiveButton("Adicionar") { _, _ ->
                val num = et.text.toString().toIntOrNull()
                if (num != null) viewModel.adicionarMesa(num, 4)
                else Toast.makeText(requireContext(), "Número inválido", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarExcluir(mesa: Mesa) {
        AlertDialog.Builder(requireContext())
            .setTitle("Excluir Mesa ${mesa.numero}?")
            .setMessage("Esta ação não pode ser desfeita.")
            .setPositiveButton("Excluir") { _, _ -> viewModel.excluirMesa(mesa) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun confirmarLiberarForca(mesa: Mesa) {
        AlertDialog.Builder(requireContext())
            .setTitle("Liberar Mesa ${mesa.numero}?")
            .setMessage("O pedido em aberto será perdido.")
            .setPositiveButton("Liberar") { _, _ -> viewModel.liberarMesa(mesa) }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun abrirPedido(pedidoId: Int, mesaId: Int, mesaNumero: Int) {
        val intent = Intent(requireContext(), PedidoActivity::class.java).apply {
            putExtra(PedidoActivity.EXTRA_PEDIDO_ID, pedidoId)
            putExtra(PedidoActivity.EXTRA_MESA_ID, mesaId)
            putExtra(PedidoActivity.EXTRA_MESA_NUMERO, mesaNumero)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
