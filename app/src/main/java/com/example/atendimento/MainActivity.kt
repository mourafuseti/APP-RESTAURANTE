package com.example.atendimento

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.atendimento.databinding.ActivityMainBinding
import com.example.atendimento.ui.caixa.CaixaFragment
import com.example.atendimento.ui.cardapio.CardapioFragment
import com.example.atendimento.ui.config.ConfiguracoesFragment
import com.example.atendimento.ui.dashboard.DashboardFragment
import com.example.atendimento.ui.mesas.MesasFragment
import com.example.atendimento.ui.pdv.PdvFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        aplicarTema()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, 0)
            binding.bottomNav.setPadding(0, 0, 0, bars.bottom)
            insets
        }

        if (savedInstanceState == null) {
            showFragment(DashboardFragment(), "dashboard")
        }

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_dashboard -> showFragment(DashboardFragment(), "dashboard")
                R.id.nav_mesas -> showFragment(MesasFragment(), "mesas")
                R.id.nav_pdv -> showFragment(PdvFragment(), "pdv")
                R.id.nav_cardapio -> showFragment(CardapioFragment(), "cardapio")
                R.id.nav_caixa -> showFragment(CaixaFragment(), "caixa")
                R.id.nav_config -> showFragment(ConfiguracoesFragment(), "config")
            }
            true
        }
    }

    private fun aplicarTema() {
        val prefs = (application as RestauranteApp).config
        if (prefs.temaNome == "Escuro") {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
        val tema = when (prefs.temaNome) {
            "Verde"    -> R.style.Theme_Atendimento_Verde
            "Vermelho" -> R.style.Theme_Atendimento_Vermelho
            "Roxo"     -> R.style.Theme_Atendimento_Roxo
            "Laranja"  -> R.style.Theme_Atendimento_Laranja
            "Escuro"   -> R.style.Theme_Atendimento_Escuro
            else       -> R.style.Theme_Atendimento
        }
        setTheme(tema)
    }

    private fun showFragment(fragment: Fragment, tag: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment, tag)
            .commit()
    }
}
