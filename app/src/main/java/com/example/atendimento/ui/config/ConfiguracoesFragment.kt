package com.example.atendimento.ui.config

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.atendimento.R
import com.example.atendimento.RestauranteApp
import com.example.atendimento.data.entity.Mesa
import com.example.atendimento.data.prefs.ConfigPrefs
import com.example.atendimento.databinding.FragmentConfiguracoesBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import java.io.File
import java.io.FileOutputStream

class ConfiguracoesFragment : Fragment() {

    private var _binding: FragmentConfiguracoesBinding? = null
    private val binding get() = _binding!!

    private lateinit var config: ConfigPrefs
    private val temas = listOf("Azul", "Verde", "Vermelho", "Roxo", "Laranja", "Escuro")
    private val temasCores = listOf(0xFF1976D2, 0xFF2E7D32, 0xFFC62828, 0xFF6A1B9A, 0xFFE65100, 0xFF3E2723)

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { salvarLogo(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?) =
        FragmentConfiguracoesBinding.inflate(inflater, container, false).also { _binding = it }.root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        config = (requireActivity().application as RestauranteApp).config

        carregarIdentidade()
        configurarTemas()
        configurarMesas()
        renderizarGarcons()
        carregarPadroes()

        binding.btnEscolherLogo.setOnClickListener { pickImageLauncher.launch("image/*") }
        binding.btnSalvarIdentidade.setOnClickListener { salvarIdentidade() }
        binding.btnSalvarPadroes.setOnClickListener { salvarPadroes() }
        binding.btnAdicionarMesa.setOnClickListener { adicionarMesa() }
        binding.btnGerarMesas.setOnClickListener { dialogGerarMesas() }
        binding.btnAdicionarGarcom.setOnClickListener { adicionarGarcom() }
    }

    // ─── Identidade ────────────────────────────────────────────────────────────

    private fun carregarIdentidade() {
        binding.etNomeEstabelecimento.setText(config.nomeEstabelecimento)
        binding.etSubTitulo.setText(config.subTitulo)
        binding.etTelefone.setText(config.telefone)
        binding.etEndereco.setText(config.endereco)
        carregarLogoSalvo()
    }

    private fun carregarLogoSalvo() {
        val path = config.logoPath
        if (path.isNotEmpty() && File(path).exists()) {
            binding.ivLogo.setImageBitmap(BitmapFactory.decodeFile(path))
        } else {
            binding.ivLogo.setImageResource(R.drawable.bg_logo_placeholder)
        }
    }

    private fun salvarLogo(uri: Uri) {
        try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return
            val file = File(requireContext().filesDir, "logo_estabelecimento.jpg")
            FileOutputStream(file).use { out -> inputStream.copyTo(out) }
            config.logoPath = file.absolutePath
            carregarLogoSalvo()
            Toast.makeText(requireContext(), "Logo atualizada!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Erro ao salvar logo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun salvarIdentidade() {
        config.nomeEstabelecimento = binding.etNomeEstabelecimento.text.toString().trim().ifEmpty { "Meu Restaurante" }
        config.subTitulo = binding.etSubTitulo.text.toString().trim()
        config.telefone = binding.etTelefone.text.toString().trim()
        config.endereco = binding.etEndereco.text.toString().trim()
        Toast.makeText(requireContext(), "Identidade salva!", Toast.LENGTH_SHORT).show()
    }

    // ─── Temas ─────────────────────────────────────────────────────────────────

    private fun configurarTemas() {
        val ll = binding.llTemas
        ll.removeAllViews()
        val temaSalvo = config.temaNome
        temas.forEachIndexed { i, nome ->
            val btn = MaterialButton(requireContext()).apply {
                text = nome
                setBackgroundColor(temasCores[i].toInt() or 0xFF000000.toInt())
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(32, 16, 32, 16)
                val lp = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                lp.setMargins(0, 0, 12, 0)
                layoutParams = lp
                cornerRadius = 24
                strokeWidth = if (nome == temaSalvo) 6 else 0
                strokeColor = android.content.res.ColorStateList.valueOf(0xFFFFFFFF.toInt())
            }
            btn.setOnClickListener {
                config.temaNome = nome
                if (nome == "Escuro") AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
                else AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
                requireActivity().recreate()
            }
            ll.addView(btn)
        }
        binding.tvTemaSelecionado.text = "Tema atual: $temaSalvo"
    }

    // ─── Mesas ─────────────────────────────────────────────────────────────────

    private fun configurarMesas() {
        val repo = (requireActivity().application as RestauranteApp).repository
        repo.mesas.observe(viewLifecycleOwner) { mesas ->
            binding.tvQtdeMesas.text = mesas.size.toString()
        }
    }

    private fun adicionarMesa() {
        val numero = binding.etNumeroMesa.text.toString().trim().toIntOrNull()
        val lugares = binding.etLugaresMesa.text.toString().trim().toIntOrNull() ?: 4
        if (numero == null || numero <= 0) {
            Toast.makeText(requireContext(), "Informe um número de mesa válido", Toast.LENGTH_SHORT).show()
            return
        }
        (requireActivity().application as RestauranteApp).repository.inserirMesa(Mesa(numero = numero, capacidade = lugares))
        binding.etNumeroMesa.setText("")
        Toast.makeText(requireContext(), "Mesa $numero adicionada!", Toast.LENGTH_SHORT).show()
    }

    private fun dialogGerarMesas() {
        val et = android.widget.EditText(requireContext()).apply {
            hint = "Ex: 1 a 20"
            inputType = android.text.InputType.TYPE_CLASS_TEXT
        }
        val layout = android.widget.LinearLayout(requireContext()).apply {
            setPadding(48, 16, 48, 8)
            addView(et)
        }
        AlertDialog.Builder(requireContext())
            .setTitle("Gerar Mesas em Lote")
            .setMessage("Digite o intervalo (ex: 1 a 20)")
            .setView(layout)
            .setPositiveButton("Gerar") { _, _ ->
                val match = Regex("""(\d+)\s*(?:[aA]|-)\s*(\d+)""").find(et.text.toString().trim())
                if (match != null) {
                    val de = match.groupValues[1].toInt()
                    val ate = match.groupValues[2].toInt()
                    if (de > 0 && ate >= de && (ate - de) < 100) {
                        val repo = (requireActivity().application as RestauranteApp).repository
                        for (n in de..ate) repo.inserirMesa(Mesa(numero = n, capacidade = 4))
                        Toast.makeText(requireContext(), "Mesas $de a $ate criadas!", Toast.LENGTH_SHORT).show()
                    } else Toast.makeText(requireContext(), "Intervalo inválido", Toast.LENGTH_SHORT).show()
                } else Toast.makeText(requireContext(), "Use o formato: 1 a 20", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null).show()
    }

    // ─── Garçons ───────────────────────────────────────────────────────────────

    private fun renderizarGarcons() {
        val ll = binding.llGarcons
        ll.removeAllViews()
        val lista = config.listaGarcons
        if (lista.isEmpty()) {
            val tv = android.widget.TextView(requireContext()).apply {
                text = "Nenhum garçom cadastrado"
                textSize = 13f
                setTextColor(requireContext().getColor(R.color.on_surface_variant))
            }
            ll.addView(tv)
            return
        }
        lista.forEach { nome ->
            val chip = Chip(requireContext()).apply {
                text = nome
                isCloseIconVisible = true
                setOnCloseIconClickListener { removerGarcom(nome) }
            }
            ll.addView(chip)
        }
    }

    private fun adicionarGarcom() {
        val nome = binding.etNovoGarcom.text.toString().trim()
        if (nome.isEmpty()) {
            Toast.makeText(requireContext(), "Digite o nome do garçom", Toast.LENGTH_SHORT).show()
            return
        }
        val lista = config.listaGarcons.toMutableList()
        if (lista.contains(nome)) {
            Toast.makeText(requireContext(), "Garçom já cadastrado", Toast.LENGTH_SHORT).show()
            return
        }
        lista.add(nome)
        config.listaGarcons = lista
        binding.etNovoGarcom.setText("")
        renderizarGarcons()
        Toast.makeText(requireContext(), "$nome adicionado!", Toast.LENGTH_SHORT).show()
    }

    private fun removerGarcom(nome: String) {
        AlertDialog.Builder(requireContext())
            .setTitle("Remover $nome?")
            .setPositiveButton("Remover") { _, _ ->
                val lista = config.listaGarcons.toMutableList()
                lista.remove(nome)
                config.listaGarcons = lista
                renderizarGarcons()
            }
            .setNegativeButton("Cancelar", null).show()
    }

    // ─── Padrões ───────────────────────────────────────────────────────────────

    private fun carregarPadroes() {
        val cover = config.valorCoverPadrao
        if (cover > 0) binding.etValorCoverPadrao.setText(cover.toString())
        binding.etGarcomPadrao.setText(config.garcomPadrao)
        binding.switchImprimirAuto.isChecked = config.imprimirAutomatico
    }

    private fun salvarPadroes() {
        config.valorCoverPadrao = binding.etValorCoverPadrao.text.toString().toDoubleOrNull() ?: 0.0
        config.garcomPadrao = binding.etGarcomPadrao.text.toString().trim()
        config.imprimirAutomatico = binding.switchImprimirAuto.isChecked
        Toast.makeText(requireContext(), "Padrões salvos!", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
