package com.example.data.local

import android.content.Context
import androidx.room.*
import com.example.data.model.GratitudeEntry
import com.example.data.model.ManifestationGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface VisionDao {
    // Manifestations
    @Query("SELECT * FROM manifestation_goals ORDER BY createdAt DESC")
    fun getAllGoals(): Flow<List<ManifestationGoal>>

    @Query("SELECT * FROM manifestation_goals WHERE id = :id LIMIT 1")
    suspend fun getGoalById(id: Int): ManifestationGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: ManifestationGoal): Long

    @Update
    suspend fun updateGoal(goal: ManifestationGoal)

    @Delete
    suspend fun deleteGoal(goal: ManifestationGoal)

    // Gratitude Journal
    @Query("SELECT * FROM gratitude_entries ORDER BY timestamp DESC")
    fun getAllGratitudeEntries(): Flow<List<GratitudeEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGratitudeEntry(entry: GratitudeEntry): Long

    @Delete
    suspend fun deleteGratitudeEntry(entry: GratitudeEntry)
}

@Database(entities = [ManifestationGoal::class, GratitudeEntry::class], version = 1, exportSchema = false)
abstract class VisionDatabase : RoomDatabase() {
    abstract fun visionDao(): VisionDao

    companion object {
        @Volatile
        private var INSTANCE: VisionDatabase? = null

        fun getDatabase(context: Context): VisionDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    VisionDatabase::class.java,
                    "my_life_vision_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
