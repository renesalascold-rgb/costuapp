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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    val chest: Double? = null,
    val backLength: Double? = null,
    val shoulders: Double? = null,
    val neck: Double? = null,
    val sleeve: Double? = null,
    val arm: Double? = null,
    val shirtLength: Double? = null,
    val height: Double? = null,
    val skirtLength: Double? = null,
    val frontLength: Double? = null,
    val bustHeight: Double? = null,
    val bustSpan: Double? = null,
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
        chest?.let { put(MeasurementKey.CHEST, it) }
        backLength?.let { put(MeasurementKey.BACK_LENGTH, it) }
        shoulders?.let { put(MeasurementKey.SHOULDERS, it) }
        neck?.let { put(MeasurementKey.NECK, it) }
        sleeve?.let { put(MeasurementKey.SLEEVE, it) }
        arm?.let { put(MeasurementKey.ARM, it) }
        shirtLength?.let { put(MeasurementKey.SHIRT_LENGTH, it) }
        height?.let { put(MeasurementKey.HEIGHT, it) }
        skirtLength?.let { put(MeasurementKey.SKIRT_LENGTH, it) }
        frontLength?.let { put(MeasurementKey.FRONT_LENGTH, it) }
        bustHeight?.let { put(MeasurementKey.BUST_HEIGHT, it) }
        bustSpan?.let { put(MeasurementKey.BUST_SPAN, it) }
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
            chest = m[MeasurementKey.CHEST],
            backLength = m[MeasurementKey.BACK_LENGTH],
            shoulders = m[MeasurementKey.SHOULDERS],
            neck = m[MeasurementKey.NECK],
            sleeve = m[MeasurementKey.SLEEVE],
            arm = m[MeasurementKey.ARM],
            shirtLength = m[MeasurementKey.SHIRT_LENGTH],
            height = m[MeasurementKey.HEIGHT],
            skirtLength = m[MeasurementKey.SKIRT_LENGTH],
            frontLength = m[MeasurementKey.FRONT_LENGTH],
            bustHeight = m[MeasurementKey.BUST_HEIGHT],
            bustSpan = m[MeasurementKey.BUST_SPAN],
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

@Database(entities = [ProfileEntity::class, TutorialProgressEntity::class], version = 3, exportSchema = false)
abstract class CostupDatabase : RoomDatabase() {
    abstract fun profiles(): ProfileDao
    abstract fun progress(): ProgressDao

    companion object {
        @Volatile private var instance: CostupDatabase? = null

        /** v2: medidas de torso y brazos. Conserva los perfiles que ya existían. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                for (c in listOf("chest", "backLength", "shoulders", "neck", "sleeve", "arm", "shirtLength", "height")) {
                    db.execSQL("ALTER TABLE profiles ADD COLUMN $c REAL")
                }
            }
        }

        /** v3: medidas para faldas, blusas y vestidos. */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                for (c in listOf("skirtLength", "frontLength", "bustHeight", "bustSpan")) {
                    db.execSQL("ALTER TABLE profiles ADD COLUMN $c REAL")
                }
            }
        }

        fun get(context: Context): CostupDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, CostupDatabase::class.java, "costup.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .build().also { instance = it }
        }
    }
}
