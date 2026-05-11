package com.example.atendimento.ui.caixa

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.Pedido
import com.example.atendimento.data.entity.StatusPedido
import com.example.atendimento.data.entity.TipoPedido
import com.example.atendimento.databinding.DialogCupomBinding
import com.example.atendimento.databinding.FragmentCaixaBinding
import com.example.atendimento.util.CupomUtils
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class CaixaFragment : Fragment() {

    private var _binding: FragmentCaixaBinding? = null
    private val binding get() = _binding!!
    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    private val viewModel: CaixaViewModel by viewModels {
        CaixaViewModel.Factory((requireActivity().application as RestauranteApp).repository)
    }

    private lateinit var adapter: PedidoCaixaAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentCaixaBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = PedidoCaixaAdapter { pedido -> reimprimir(pedido) }
        binding.rvPedidos.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPedidos.adapter = adapter

        viewModel.labelData.observe(viewLifecycleOwner) { label ->
            binding.tvDataSelecionada.text = label
            binding.tvLabelTotal.text = "TOTAL DO DIA"
            binding.btnDiaProximo.isEnabled = !viewModel.isHoje()
            binding.btnDiaProximo.alpha = if (viewModel.isHoje()) 0.3f else 1f
        }

        viewModel.totalDia.observe(viewLifecycleOwner) {
            binding.tvTotalDia.text = fmt.format(it ?: 0.0)
        }

        viewModel.pedidosPeriodo.observe(viewLifecycleOwner) { pedidos ->
            val fechados = pedidos.filter { it.status == StatusPedido.FECHADO }
            val cancelados = pedidos.filter { it.status == StatusPedido.CANCELADO }
            val mesas = fechados.filter { it.tipo == TipoPedido.MESA }
            val balcao = fechados.filter { it.tipo == TipoPedido.BALCAO }

            binding.tvQtdePedidos.text = "${fechados.size} fechados  •  ${cancelados.size} cancelados"
            binding.tvMesas.text = "${mesas.size} mesas — ${fmt.format(mesas.sumOf { it.totalPago ?: 0.0 })}"
            binding.tvBalcao.text = "${balcao.size} balcão — ${fmt.format(balcao.sumOf { it.totalPago ?: 0.0 })}"
            binding.tvTotalPeriodo.text = fmt.format(fechados.sumOf { it.totalPago ?: 0.0 })

            adapter.submitList(fechados.sortedByDescending { it.dataHoraFechamento })
        }

        binding.btnHoje.setOnClickListener { viewModel.setHoje() }
        binding.btnDiaAnterior.setOnClickListener { viewModel.diaAnterior() }
        binding.btnDiaProximo.setOnClickListener { viewModel.diaProximo() }
        binding.btnCalendario.setOnClickListener { abrirCalendario() }
    }

    private fun abrirCalendario() {
        val hoje = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, day -> viewModel.setDia(year, month, day) },
            hoje.get(Calendar.YEAR),
            hoje.get(Calendar.MONTH),
            hoje.get(Calendar.DAY_OF_MONTH)
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
            show()
        }
    }

    private fun reimprimir(pedido: Pedido) {
        viewModel.carregarItensPedido(pedido.id) { itens ->
            val texto = CupomUtils.gerar(pedido, itens)
            val cb = DialogCupomBinding.inflate(layoutInflater)
            cb.tvCupom.text = texto
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Cupom #${pedido.id} — Reimprimir")
                .setView(cb.root)
                .setPositiveButton("Fechar", null)
                .create()
            cb.btnCompartilhar.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, texto)
                    putExtra(Intent.EXTRA_SUBJECT, "Cupom #${pedido.id}")
                }
                startActivity(Intent.createChooser(intent, "Imprimir / Compartilhar"))
            }
            dialog.show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
