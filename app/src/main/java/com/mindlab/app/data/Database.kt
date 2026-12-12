package com.mindlab.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Resultado de un ejercicio completado. Todos los módulos guardan aquí sus intentos,
 * de modo que XP, rachas y estadísticas se calculan siempre desde la misma fuente.
 */
@Entity(tableName = "exercise_results")
data class ExerciseResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val module: String,
    val exerciseType: String,
    val exerciseId: String,
    val difficulty: Int,
    val correct: Boolean,
    val score: Int,
    val durationMs: Long,
    val xpEarned: Int,
    val timestamp: Long
)

@Dao
interface ResultDao {
    @Insert
    suspend fun insert(result: ExerciseResult)

    @Query("SELECT * FROM exercise_results ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ExerciseResult>>

    @Query("DELETE FROM exercise_results")
    suspend fun deleteAll()

    @Query("SELECT * FROM exercise_results WHERE exerciseType = :type ORDER BY timestamp DESC LIMIT 1")
    suspend fun lastForType(type: String): ExerciseResult?

    @Query("SELECT DISTINCT exerciseId FROM exercise_results WHERE exerciseType = :type")
    suspend fun exerciseIds(type: String): List<String>

    @Query("SELECT MAX(difficulty) FROM exercise_results WHERE exerciseType = :type AND correct = 1")
    suspend fun bestLevel(type: String): Int?
}

// IMPORTANTE: al añadir tablas en fases futuras se subirá la versión con una Migration
// explícita. Nunca se usará fallbackToDestructiveMigration, para no borrar el progreso.
@Database(entities = [ExerciseResult::class], version = 1, exportSchema = false)
abstract class MindLabDatabase : RoomDatabase() {
    abstract fun resultDao(): ResultDao

    companion object {
        fun build(context: Context): MindLabDatabase =
            Room.databaseBuilder(context, MindLabDatabase::class.java, "mindlab.db").build()
    }
}
