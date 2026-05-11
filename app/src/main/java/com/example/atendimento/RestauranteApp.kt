package com.example.atendimento

import android.app.Application
import com.example.atendimento.data.db.DbHelper
import com.example.atendimento.data.prefs.ConfigPrefs
import com.example.atendimento.data.repository.RestauranteRepository
import kotlinx.coroutines.MainScope

class RestauranteApp : Application() {

    private val appScope = MainScope()

    val database by lazy { DbHelper(this) }
    val repository by lazy { RestauranteRepository(database, appScope) }
    val config by lazy { ConfigPrefs(this) }
}
