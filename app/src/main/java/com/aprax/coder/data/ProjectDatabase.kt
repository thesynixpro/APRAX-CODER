package com.aprax.coder.data

import android.content.Context
import androidx.room.*

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val uri: String,
    val name: String,
    val lastOpened: Long = System.currentTimeMillis()
)

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY lastOpened DESC")
    suspend fun all(): List<ProjectEntity>
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)
    @Query("DELETE FROM projects WHERE uri = :uri")
    suspend fun delete(uri: String)
}

@Database(entities = [ProjectEntity::class], version = 1, exportSchema = false)
abstract class ProjectDatabase : RoomDatabase() {
    abstract fun projects(): ProjectDao
    companion object {
        @Volatile private var INSTANCE: ProjectDatabase? = null
        fun get(context: Context): ProjectDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext,
                ProjectDatabase::class.java, "aprax-coder.db").build().also { INSTANCE = it }
        }
    }
}
