package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "manifestation_goals")
data class ManifestationGoal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val category: String,
    val imageUrl: String, // Dynamic URL or local preset theme
    val targetDate: String, // Format: YYYY-MM-DD
    val customAffirmation: String, // Affirmation based on this goal
    val dailyReminderTime: String? = null, // e.g., "09:30" - null if disabled
    val isAchieved: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "gratitude_entries")
data class GratitudeEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val linkedGoalId: Int? = null, // Optional link to a manifestation goal
    val vibrationRating: Int = 3 // Standard vibrations 1-5 (Paz, Armonía, Gratitud, Amor, Abundancia)
)
