package com.rene.costup.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.rene.costup.pattern.Gender

/** Lo último que se eligió: sección, persona, ancho de tela y lo ya comprado de cada lista. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("costup", Context.MODE_PRIVATE)

    private var genderState by mutableStateOf(Gender.entries.firstOrNull { it.name == sp.getString("seccion", null) } ?: Gender.WOMEN)
    var gender: Gender
        get() = genderState
        set(v) { genderState = v; sp.edit().putString("seccion", v.name).apply() }

    private var profileState by mutableLongStateOf(sp.getLong("perfil", 0L))
    /** Con las medidas de quién se trazan los moldes. */
    var profileId: Long
        get() = profileState
        set(v) { profileState = v; sp.edit().putLong("perfil", v).apply() }

    private var widthState by mutableIntStateOf(sp.getInt("ancho_tela", 150))
    var fabricWidth: Int
        get() = widthState
        set(v) { widthState = v; sp.edit().putInt("ancho_tela", v).apply() }

    fun bought(design: String): Set<String> = sp.getStringSet("lista_$design", null).orEmpty().toSet()
    fun setBought(design: String, items: Set<String>) = sp.edit().putStringSet("lista_$design", items).apply()
}
