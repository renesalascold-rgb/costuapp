package com.rene.costup

import android.content.Context
import com.rene.costup.content.ContentRepository
import com.rene.costup.data.CostupDatabase
import com.rene.costup.data.Prefs
import com.rene.costup.data.ProfileEntity
import com.rene.costup.data.TutorialProgressEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/** Dependencias compartidas de la app (sin red, todo local). */
class AppContainer private constructor(context: Context) {
    val db: CostupDatabase = CostupDatabase.get(context)
    val content: ContentRepository = ContentRepository(context.applicationContext)
    val prefs: Prefs = Prefs(context)

    // Se leen una vez al abrir y quedan a la mano: las pantallas aparecen ya con sus datos.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Personas medidas; null mientras se leen por primera vez. */
    val people: StateFlow<List<ProfileEntity>?> = shared(db.profiles().all())
    /** Avance de los tutoriales; null mientras se lee por primera vez. */
    val progress: StateFlow<List<TutorialProgressEntity>?> = shared(db.progress().all())

    private fun <T> shared(flow: Flow<T?>): StateFlow<T?> = flow.stateIn(scope, SharingStarted.Eagerly, null)

    companion object {
        @Volatile private var instance: AppContainer? = null
        fun get(context: Context): AppContainer = instance ?: synchronized(this) {
            instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
}
