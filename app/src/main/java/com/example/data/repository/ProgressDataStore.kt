package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.StudySection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyDataStore: DataStore<Preferences> by preferencesDataStore(name = "du_master_progress")

data class UserStudyProgress(
    val mcqAnswers: Map<String, String> = emptyMap(), // mcqId -> selected option ("ক","খ","গ","ঘ")
    val mcqCorrectIds: Set<String> = emptySet(),
    val bookmarkedChapters: Set<String> = emptySet(),
    val bookmarkedItems: Set<String> = emptySet(), // "chapterId|section|itemId|label"
    val completedChapters: Set<String> = emptySet(),
    val lastChapterId: String? = null,
    val lastSection: StudySection = StudySection.THEORY,
    val isPracticeMode: Boolean = true
)

class ProgressDataStore(private val context: Context) {

    val progressFlow: Flow<UserStudyProgress> = context.studyDataStore.data.map { prefs ->
        val rawAnswers = prefs[KEY_MCQ_ANSWERS] ?: emptySet()
        val answerMap = buildMap {
            for (entry in rawAnswers) {
                val sep = entry.indexOf('|')
                if (sep > 0) {
                    put(entry.substring(0, sep), entry.substring(sep + 1))
                }
            }
        }
        val lastSecName = prefs[KEY_LAST_SECTION]
        val lastSec = StudySection.entries.firstOrNull { it.name == lastSecName } ?: StudySection.THEORY

        UserStudyProgress(
            mcqAnswers = answerMap,
            mcqCorrectIds = prefs[KEY_MCQ_CORRECT] ?: emptySet(),
            bookmarkedChapters = prefs[KEY_BOOKMARKED_CHAPTERS] ?: emptySet(),
            bookmarkedItems = prefs[KEY_BOOKMARKED_ITEMS] ?: emptySet(),
            completedChapters = prefs[KEY_COMPLETED_CHAPTERS] ?: emptySet(),
            lastChapterId = prefs[KEY_LAST_CHAPTER_ID],
            lastSection = lastSec,
            isPracticeMode = prefs[KEY_PRACTICE_MODE] ?: true
        )
    }

    suspend fun recordMcqAnswer(mcqId: String, chosenOption: String, isCorrect: Boolean) {
        context.studyDataStore.edit { prefs ->
            val current = (prefs[KEY_MCQ_ANSWERS] ?: emptySet())
                .filterNot { it.startsWith("$mcqId|") }
                .toMutableSet()
            current.add("$mcqId|$chosenOption")
            prefs[KEY_MCQ_ANSWERS] = current

            val correctSet = (prefs[KEY_MCQ_CORRECT] ?: emptySet()).toMutableSet()
            if (isCorrect) correctSet.add(mcqId) else correctSet.remove(mcqId)
            prefs[KEY_MCQ_CORRECT] = correctSet
        }
    }

    suspend fun clearChapterMcqAnswers(mcqIds: Collection<String>) {
        val idSet = mcqIds.toSet()
        context.studyDataStore.edit { prefs ->
            val current = (prefs[KEY_MCQ_ANSWERS] ?: emptySet())
                .filterNot { entry ->
                    val sep = entry.indexOf('|')
                    sep > 0 && entry.substring(0, sep) in idSet
                }
                .toSet()
            prefs[KEY_MCQ_ANSWERS] = current
            prefs[KEY_MCQ_CORRECT] = (prefs[KEY_MCQ_CORRECT] ?: emptySet()) - idSet
        }
    }

    suspend fun toggleBookmarkItem(bookmarkKey: String) {
        context.studyDataStore.edit { prefs ->
            val set = (prefs[KEY_BOOKMARKED_ITEMS] ?: emptySet()).toMutableSet()
            if (bookmarkKey in set) set.remove(bookmarkKey) else set.add(bookmarkKey)
            prefs[KEY_BOOKMARKED_ITEMS] = set
        }
    }

    suspend fun toggleChapterBookmark(chapterId: String) {
        context.studyDataStore.edit { prefs ->
            val set = (prefs[KEY_BOOKMARKED_CHAPTERS] ?: emptySet()).toMutableSet()
            if (chapterId in set) set.remove(chapterId) else set.add(chapterId)
            prefs[KEY_BOOKMARKED_CHAPTERS] = set
        }
    }

    suspend fun toggleChapterCompleted(chapterId: String) {
        context.studyDataStore.edit { prefs ->
            val set = (prefs[KEY_COMPLETED_CHAPTERS] ?: emptySet()).toMutableSet()
            if (chapterId in set) set.remove(chapterId) else set.add(chapterId)
            prefs[KEY_COMPLETED_CHAPTERS] = set
        }
    }

    suspend fun updateLastRead(chapterId: String, section: StudySection) {
        context.studyDataStore.edit { prefs ->
            prefs[KEY_LAST_CHAPTER_ID] = chapterId
            prefs[KEY_LAST_SECTION] = section.name
        }
    }

    suspend fun setPracticeMode(enabled: Boolean) {
        context.studyDataStore.edit { prefs ->
            prefs[KEY_PRACTICE_MODE] = enabled
        }
    }

    companion object {
        private val KEY_MCQ_ANSWERS = stringSetPreferencesKey("mcq_answers")
        private val KEY_MCQ_CORRECT = stringSetPreferencesKey("mcq_correct_ids")
        private val KEY_BOOKMARKED_CHAPTERS = stringSetPreferencesKey("bookmarked_chapters")
        private val KEY_BOOKMARKED_ITEMS = stringSetPreferencesKey("bookmarked_items")
        private val KEY_COMPLETED_CHAPTERS = stringSetPreferencesKey("completed_chapters")
        private val KEY_LAST_CHAPTER_ID = stringPreferencesKey("last_chapter_id")
        private val KEY_LAST_SECTION = stringPreferencesKey("last_section")
        private val KEY_PRACTICE_MODE = booleanPreferencesKey("practice_mode")
    }
}
