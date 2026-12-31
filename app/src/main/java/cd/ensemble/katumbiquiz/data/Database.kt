package cd.ensemble.katumbiquiz.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** One finished game. */
@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playedAt: Long,
    val kind: String,          // NORMAL, QUICK, DAILY, ERRORS
    val mode: String,          // TRAINING or EXAM
    val levelLabel: String,    // "Facile", "Moyen", "Difficile" or "Tous niveaux"
    val categoriesLabel: String,
    val total: Int,
    val correct: Int,
    val durationMs: Long,
)

/** Cumulative record for one question: used for statistics and to avoid repeating recent questions. */
@Entity(tableName = "seen")
data class SeenEntity(
    @PrimaryKey val questionId: Int,
    val lastSeen: Long,
    val timesSeen: Int,
    val timesCorrect: Int,
)

@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val questionId: Int, val addedAt: Long)

@Dao
interface QuizDao {
    @Insert
    suspend fun insertGame(game: GameEntity): Long

    @Query("SELECT * FROM games ORDER BY playedAt DESC")
    fun games(): Flow<List<GameEntity>>

    @Query("SELECT * FROM seen")
    fun seenFlow(): Flow<List<SeenEntity>>

    @Query("SELECT * FROM seen")
    suspend fun seen(): List<SeenEntity>

    @Query("SELECT * FROM seen WHERE questionId = :id")
    suspend fun seenOne(id: Int): SeenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSeen(s: SeenEntity)

    @Transaction
    suspend fun recordAnswers(answers: List<Pair<Int, Boolean>>, now: Long) {
        for ((id, ok) in answers) {
            val old = seenOne(id)
            upsertSeen(
                SeenEntity(
                    questionId = id, lastSeen = now,
                    timesSeen = (old?.timesSeen ?: 0) + 1,
                    timesCorrect = (old?.timesCorrect ?: 0) + if (ok) 1 else 0,
                )
            )
        }
    }

    @Query("SELECT questionId FROM favorites")
    fun favoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(f: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE questionId = :id")
    suspend fun removeFavorite(id: Int)

    @Query("DELETE FROM games")
    suspend fun clearGames()

    @Query("DELETE FROM seen")
    suspend fun clearSeen()
}

@Database(entities = [GameEntity::class, SeenEntity::class, FavoriteEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): QuizDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "katumbi_quiz.db").build()
    }
}
