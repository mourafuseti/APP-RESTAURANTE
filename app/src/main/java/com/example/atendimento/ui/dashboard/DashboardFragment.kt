package com.example.atendimento.ui.dashboard

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.atendimento.R
import com.example.atendimento.RestauranteApp
import com.example.atendimento.databinding.FragmentDashboardBinding
import java.io.File
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val fmt = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
    private val dateFmt = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("pt", "BR"))

    private val viewModel: DashboardViewModel by viewModels {
        DashboardViewModel.Factory((requireActivity().application as RestauranteApp).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentDashboardBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvDataHora.text = dateFmt.format(Date())

        val config = (requireActivity().application as RestauranteApp).config
        binding.tvNomeEstabelecimento.text = config.nomeEstabelecimento

        binding.tvSubTitulo.text = config.subTitulo
        binding.tvSubTitulo.visibility = if (config.subTitulo.isNotEmpty()) View.VISIBLE else View.GONE

        if (config.telefone.isNotEmpty()) {
            binding.tvTelefone.text = "📞 ${config.telefone}"
            binding.tvTelefone.visibility = View.VISIBLE
        }
        if (config.endereco.isNotEmpty()) {
            binding.tvEndereco.text = "📍 ${config.endereco}"
            binding.tvEndereco.visibility = View.VISIBLE
        }

        val logoPath = config.logoPath
        if (logoPath.isNotEmpty()) {
            val file = File(logoPath)
            if (file.exists()) {
                val bmp = BitmapFactory.decodeFile(logoPath)
                binding.ivLogoHeader.setImageBitmap(bmp)
            }
        }

        binding.tvPropagandaSite.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.websistemasbr.com.br")))
        }
        binding.tvPropagandaTel.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+5535999037763")))
        }

        viewModel.mesasLivres.observe(viewLifecycleOwner) {
            binding.tvMesasLivres.text = it.toString()
        }
        viewModel.mesasOcupadas.observe(viewLifecycleOwner) {
            binding.tvMesasOcupadas.text = it.toString()
        }
        viewModel.pedidosAtivos.observe(viewLifecycleOwner) {
            binding.tvPedidosAtivos.text = it.toString()
        }
        viewModel.totalDia.observe(viewLifecycleOwner) {
            binding.tvTotalDia.text = fmt.format(it ?: 0.0)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
