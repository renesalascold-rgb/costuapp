package com.rene.costup.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import com.rene.costup.pattern.MeasurementKey
import com.rene.costup.pattern.Measurements
import kotlinx.coroutines.flow.Flow

/** Perfil de medidas (todas en cm; null = sin capturar). */
@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val waist: Double? = null,
    val hip: Double? = null,
    val waistToHip: Double? = null,
    val bodyRise: Double? = null,
    val outsideLeg: Double? = null,
    val insideLeg: Double? = null,
    val thigh: Double? = null,
    val knee: Double? = null,
    val hem: Double? = null,
) {
    fun measurements(): Measurements = buildMap<MeasurementKey, Double> {
        waist?.let { put(MeasurementKey.WAIST, it) }
        hip?.let { put(MeasurementKey.HIP, it) }
        waistToHip?.let { put(MeasurementKey.WAIST_TO_HIP, it) }
        bodyRise?.let { put(MeasurementKey.BODY_RISE, it) }
        outsideLeg?.let { put(MeasurementKey.OUTSIDE_LEG, it) }
        insideLeg?.let { put(MeasurementKey.INSIDE_LEG, it) }
        thigh?.let { put(MeasurementKey.THIGH, it) }
        knee?.let { put(MeasurementKey.KNEE, it) }
        hem?.let { put(MeasurementKey.HEM, it) }
    }

    companion object {
        fun from(id: Long, name: String, m: Measurements) = ProfileEntity(
            id = id,
            name = name,
            waist = m[MeasurementKey.WAIST],
            hip = m[MeasurementKey.HIP],
            waistToHip = m[MeasurementKey.WAIST_TO_HIP],
            bodyRise = m[MeasurementKey.BODY_RISE],
            outsideLeg = m[MeasurementKey.OUTSIDE_LEG],
            insideLeg = m[MeasurementKey.INSIDE_LEG],
            thigh = m[MeasurementKey.THIGH],
            knee = m[MeasurementKey.KNEE],
            hem = m[MeasurementKey.HEM],
        )
    }
}

/** Progreso de un tutorial: pasos marcados (índices separados por coma) y si está completado. */
@Entity(tableName = "tutorial_progress")
data class TutorialProgressEntity(
    @PrimaryKey val tutorialId: String,
    val doneSteps: String = "",
    val completed: Boolean = false,
) {
    fun stepSet(): Set<Int> = doneSteps.split(',').mapNotNull { it.toIntOrNull() }.toSet()
}

@Dao
interface ProfileDao {
    @Query("SELECT * FROM profiles ORDER BY name COLLATE NOCASE")
    fun all(): Flow<List<ProfileEntity>>

    @Query("SELECT * FROM profiles WHERE id = :id")
    suspend fun get(id: Long): ProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(p: ProfileEntity): Long

    @Upsert
    suspend fun upsert(p: ProfileEntity): Long

    @Delete
    suspend fun delete(p: ProfileEntity)
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM tutorial_progress")
    fun all(): Flow<List<TutorialProgressEntity>>

    @Upsert
    suspend fun upsert(p: TutorialProgressEntity)
}

@Database(entities = [ProfileEntity::class, TutorialProgressEntity::class], version = 1, exportSchema = false)
abstract class CostupDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var instance: CostupDatabase? = null

        fun get(context: Context): CostupDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, CostupDatabase::class.java, "costup.db")
                .build().also { instance = it }
        }
    }
}
