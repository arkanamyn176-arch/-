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
import kotlinx.coroutines.flow.map

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val code: String,
    val title: String,
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val durationMs: Long,
    val sizeBytes: Long,
    val thumbnailPath: String?,
    val clipsJson: String,
    val metaJson: String,
) {
    fun toDomain(): ProjectState {
        val meta = ProjectState.parseMeta(metaJson)
        return ProjectState(
            id = id,
            code = code,
            title = title,
            createdAtMs = createdAtMs,
            updatedAtMs = updatedAtMs,
            clips = ProjectState.clipsFromJson(clipsJson),
            aspectRatio = meta.aspectRatio,
            filterPreset = meta.filterPreset,
            effectPreset = meta.effectPreset,
            adjustments = meta.adjustments,
            backgroundType = meta.backgroundType,
            backgroundColorHex = meta.backgroundColorHex,
            mutedTracks = meta.mutedTracks,
            thumbnailPath = thumbnailPath,
            hasDefaultEnding = meta.hasDefaultEnding,
        )
    }

    companion object {
        fun fromDomain(state: ProjectState): ProjectEntity = ProjectEntity(
            id = state.id,
            code = state.code,
            title = state.title,
            createdAtMs = state.createdAtMs,
            updatedAtMs = state.updatedAtMs,
            durationMs = state.totalDurationMs,
            sizeBytes = state.estimatedSizeBytes,
            thumbnailPath = state.thumbnailPath,
            clipsJson = state.clipsToJson(),
            metaJson = state.metaToJson(),
        )
    }
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY updatedAtMs DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun count(): Int
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class ArkanDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao

    companion object {
        @Volatile
        private var INSTANCE: ArkanDatabase? = null

        fun getInstance(context: Context): ArkanDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArkanDatabase::class.java,
                    "arkan_time.db",
                ).build().also { INSTANCE = it }
            }
    }
}

class ProjectRepository(private val dao: ProjectDao) {
    val projects: Flow<List<ProjectState>> = dao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun save(project: ProjectState) {
        dao.upsert(ProjectEntity.fromDomain(project))
    }

    suspend fun delete(id: String) {
        dao.deleteById(id)
    }

    suspend fun count(): Int = dao.count()
}
