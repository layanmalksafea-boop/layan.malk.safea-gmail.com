package com.example.data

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
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val modeName: String,
    val giLevelName: String,
    val styleId: String,
    val resolutionName: String,
    val aspectName: String,
    val durationMinutes: Int,
    val encryptedPrompt: String,
    val encryptedScriptJson: String,
    val progressPercent: Int = 25,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val mediaUri: String? = null
)

@Entity(tableName = "series")
data class SeriesEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val seasonTitle: String,
    val plannedEpisodes: Int,
    val styleId: String,
    val pinnedCharacterIdsCsv: String,
    val encryptedBible: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "episodes")
data class EpisodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val seriesId: Long,
    val episodeNumber: Int,
    val title: String,
    val encryptedSummary: String,
    val encryptedScriptJson: String,
    val progressPercent: Int = 25,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val categoryAge: String,
    val appearance: String,
    val outfitGear: String,
    val voiceToneDialect: String,
    val bodyLanguage: String,
    val roleSummary: String,
    val accentHex: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_templates")
data class TemplateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String,
    val description: String,
    val defaultPrompt: String,
    val durationMinutes: Int,
    val aspectName: String,
    val styleId: String,
    val resolutionName: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "export_history")
data class ExportHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val exportType: String, // "MEDIASTORE_IMAGE", "PROJECT_JSON", "APK_SHARE", "STORYBOARD"
    val details: String,
    val outputUri: String?,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "weekly_activity")
data class WeeklyActivityEntity(
    @PrimaryKey val dayIndex: Int, // 0 = Sun ... 6 = Sat
    val dayLabelAr: String,
    val completedCount: Int,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ProjectEntity): Long

    @Query("UPDATE projects SET progressPercent = :progress, encryptedScriptJson = :scriptJson, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProgressAndScript(id: Long, progress: Int, scriptJson: String, updatedAt: Long)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface SeriesDao {
    @Query("SELECT * FROM series ORDER BY createdAt DESC")
    fun observeAllSeries(): Flow<List<SeriesEntity>>

    @Query("SELECT * FROM episodes WHERE seriesId = :seriesId ORDER BY episodeNumber ASC")
    fun observeEpisodes(seriesId: Long): Flow<List<EpisodeEntity>>

    @Query("SELECT * FROM episodes ORDER BY seriesId ASC, episodeNumber ASC")
    fun observeAllEpisodes(): Flow<List<EpisodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeries(entity: SeriesEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpisode(entity: EpisodeEntity): Long

    @Query("DELETE FROM series WHERE id = :id")
    suspend fun deleteSeries(id: Long)

    @Query("DELETE FROM episodes WHERE seriesId = :seriesId")
    suspend fun deleteEpisodesForSeries(seriesId: Long)
}

@Dao
interface CharacterDao {
    @Query("SELECT * FROM custom_characters ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CharacterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: CharacterEntity): Long

    @Query("DELETE FROM custom_characters WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TemplateDao {
    @Query("SELECT * FROM custom_templates ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: TemplateEntity): Long

    @Query("DELETE FROM custom_templates WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ExportHistoryDao {
    @Query("SELECT * FROM export_history ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ExportHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: ExportHistoryEntity): Long

    @Query("DELETE FROM export_history")
    suspend fun clearAll()
}

@Dao
interface WeeklyActivityDao {
    @Query("SELECT * FROM weekly_activity ORDER BY dayIndex ASC")
    fun observeAll(): Flow<List<WeeklyActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<WeeklyActivityEntity>)

    @Query("UPDATE weekly_activity SET completedCount = completedCount + 1, updatedAt = :now WHERE dayIndex = :dayIndex")
    suspend fun incrementDay(dayIndex: Int, now: Long)
}

@Database(
    entities = [
        ProjectEntity::class,
        SeriesEntity::class,
        EpisodeEntity::class,
        CharacterEntity::class,
        TemplateEntity::class,
        ExportHistoryEntity::class,
        WeeklyActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PixoDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun seriesDao(): SeriesDao
    abstract fun characterDao(): CharacterDao
    abstract fun templateDao(): TemplateDao
    abstract fun exportHistoryDao(): ExportHistoryDao
    abstract fun weeklyActivityDao(): WeeklyActivityDao

    companion object {
        @Volatile
        private var INSTANCE: PixoDatabase? = null

        fun getInstance(context: Context): PixoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixoDatabase::class.java,
                    "pixo_gi_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
