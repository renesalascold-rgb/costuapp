package com.rene.costup

import android.content.Context
import com.rene.costup.content.ContentRepository
import com.rene.costup.data.CostupDatabase
import com.rene.costup.data.Prefs

/** Dependencias compartidas de la app (sin red, todo local). */
class AppContainer private constructor(context: Context) {
    val db: CostupDatabase = CostupDatabase.get(context)
    val content: ContentRepository = ContentRepository(context.applicationContext)
    val prefs: Prefs = Prefs(context)

    companion object {
        @Volatile private var instance: AppContainer? = null
        fun get(context: Context): AppContainer = instance ?: synchronized(this) {
            instance ?: AppContainer(context.applicationContext).also { instance = it }
        }
    }
}
