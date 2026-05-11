package com.example.atendimento.data.prefs

import android.content.Context

class ConfigPrefs(context: Context) {
    private val p = context.getSharedPreferences("config_restaurante", Context.MODE_PRIVATE)

    var nomeEstabelecimento: String
        get() = p.getString("nome", "Meu Restaurante") ?: "Meu Restaurante"
        set(v) = p.edit().putString("nome", v).apply()

    var subTitulo: String
        get() = p.getString("subtitulo", "") ?: ""
        set(v) = p.edit().putString("subtitulo", v).apply()

    var telefone: String
        get() = p.getString("telefone", "") ?: ""
        set(v) = p.edit().putString("telefone", v).apply()

    var endereco: String
        get() = p.getString("endereco", "") ?: ""
        set(v) = p.edit().putString("endereco", v).apply()

    var logoPath: String
        get() = p.getString("logo_path", "") ?: ""
        set(v) = p.edit().putString("logo_path", v).apply()

    var temaNome: String
        get() = p.getString("tema", "Azul") ?: "Azul"
        set(v) = p.edit().putString("tema", v).apply()

    var valorCoverPadrao: Double
        get() = p.getFloat("cover_valor", 5f).toDouble()
        set(v) = p.edit().putFloat("cover_valor", v.toFloat()).apply()

    var garcomPadrao: String
        get() = p.getString("garcom_padrao", "") ?: ""
        set(v) = p.edit().putString("garcom_padrao", v).apply()

    var imprimirAutomatico: Boolean
        get() = p.getBoolean("imprimir_auto", true)
        set(v) = p.edit().putBoolean("imprimir_auto", v).apply()

    var listaGarcons: List<String>
        get() = (p.getString("lista_garcons", "") ?: "")
            .split("|").filter { it.isNotBlank() }
        set(v) = p.edit().putString("lista_garcons", v.joinToString("|")).apply()
}
