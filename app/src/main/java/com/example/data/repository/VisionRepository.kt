package com.example.data.repository

import com.example.data.local.VisionDao
import com.example.data.model.GratitudeEntry
import com.example.data.model.ManifestationGoal
import com.example.data.network.GeminiClient
import kotlinx.coroutines.flow.Flow

class VisionRepository(private val visionDao: VisionDao) {

    // Manifestations Streams
    val allGoals: Flow<List<ManifestationGoal>> = visionDao.getAllGoals()

    suspend fun getGoalById(id: Int): ManifestationGoal? {
        return visionDao.getGoalById(id)
    }

    /**
     * Adds a new goal to the database. Generates an affirmation prior to saving
     * using the Gemini REST Client (or local fallback).
     */
    suspend fun addNewGoal(
        title: String,
        description: String,
        category: String,
        imageUrl: String,
        targetDate: String,
        reminderTime: String?
    ): ManifestationGoal {
        val affirmation = GeminiClient.generateAffirmationForGoal(title, description, category)
        val goal = ManifestationGoal(
            title = title,
            description = description,
            category = category,
            imageUrl = imageUrl,
            targetDate = targetDate,
            customAffirmation = affirmation,
            dailyReminderTime = reminderTime
        )
        val id = visionDao.insertGoal(goal)
        return goal.copy(id = id.toInt())
    }

    suspend fun updateGoal(goal: ManifestationGoal) {
        visionDao.updateGoal(goal)
    }

    /**
     * Re-generates the affirmation for an existing goal via AI client.
     */
    suspend fun regenerateGoalAffirmation(goal: ManifestationGoal): ManifestationGoal {
        val newAffirmation = GeminiClient.generateAffirmationForGoal(
            goal.title,
            goal.description,
            goal.category
        )
        val updated = goal.copy(customAffirmation = newAffirmation)
        visionDao.updateGoal(updated)
        return updated
    }

    suspend fun deleteGoal(goal: ManifestationGoal) {
        visionDao.deleteGoal(goal)
    }

    // Gratitude Entries Streams
    val allGratitudes: Flow<List<GratitudeEntry>> = visionDao.getAllGratitudeEntries()

    suspend fun addGratitudeEntry(content: String, linkedGoalId: Int?, vibration: Int): GratitudeEntry {
        val entry = GratitudeEntry(
            content = content,
            linkedGoalId = linkedGoalId,
            vibrationRating = vibration
        )
        val id = visionDao.insertGratitudeEntry(entry)
        return entry.copy(id = id.toInt())
    }

    suspend fun deleteGratitudeEntry(entry: GratitudeEntry) {
        visionDao.deleteGratitudeEntry(entry)
    }

    /**
     * Dynamically loads a customized hourly affirmation based on an active manifestation target.
     */
    suspend fun getHourlyAffirmationForGoal(goal: ManifestationGoal, hour: Int): String {
        return GeminiClient.generateHourlyAffirmation(
            title = goal.title,
            description = goal.description,
            category = goal.category,
            hour = hour
        )
    }
}
