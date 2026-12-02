package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BookIndex
import com.example.data.model.ChapterDetail
import com.example.data.model.ChapterSummary
import com.example.data.model.StudySection
import com.example.data.pdf.PdfBoxRenderer
import com.example.data.repository.BookRepository
import com.example.data.repository.ProgressDataStore
import com.example.data.repository.UserStudyProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface IndexUiState {
    data object Loading : IndexUiState
    data class Success(val index: BookIndex) : IndexUiState
    data class Error(val message: String) : IndexUiState
}

sealed interface ChapterUiState {
    data object Idle : ChapterUiState
    data object Loading : ChapterUiState
    data class Success(val detail: ChapterDetail) : ChapterUiState
    data class Error(val message: String) : ChapterUiState
}

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BookRepository(application.applicationContext)
    private val progressStore = ProgressDataStore(application.applicationContext)
    val pdfRenderer = PdfBoxRenderer(application.applicationContext)

    private val _indexState = MutableStateFlow<IndexUiState>(IndexUiState.Loading)
    val indexState: StateFlow<IndexUiState> = _indexState.asStateFlow()

    private val _chapterState = MutableStateFlow<ChapterUiState>(ChapterUiState.Idle)
    val chapterState: StateFlow<ChapterUiState> = _chapterState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val progress: StateFlow<UserStudyProgress> = progressStore.progressFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserStudyProgress()
    )

    init {
        loadIndex()
    }

    fun loadIndex() {
        viewModelScope.launch {
            _indexState.value = IndexUiState.Loading
            try {
                val index = repository.getBookIndex()
                _indexState.value = IndexUiState.Success(index)
            } catch (e: Exception) {
                _indexState.value = IndexUiState.Error(e.message ?: "সূচিপত্র লোড করতে সমস্যা হয়েছে")
            }
        }
    }

    fun loadChapter(chapterId: String) {
        val current = _chapterState.value
        if (current is ChapterUiState.Success && current.detail.summary.id == chapterId) {
            return
        }
        viewModelScope.launch {
            _chapterState.value = ChapterUiState.Loading
            try {
                val detail = repository.getChapterDetail(chapterId)
                _chapterState.value = ChapterUiState.Success(detail)
            } catch (e: Exception) {
                _chapterState.value = ChapterUiState.Error(e.message ?: "অধ্যায় লোড করতে সমস্যা হয়েছে")
            }
        }
    }

    fun getAdjacentChapters(chapterId: String): Pair<ChapterSummary?, ChapterSummary?> {
        val idx = (_indexState.value as? IndexUiState.Success)?.index ?: return null to null
        val all = idx.allChapters()
        val pos = all.indexOfFirst { it.id == chapterId }
        if (pos == -1) return null to null
        val prev = all.getOrNull(pos - 1)
        val next = all.getOrNull(pos + 1)
        return prev to next
    }

    fun recordMcqAnswer(mcqId: String, chosenOption: String, correctOption: String) {
        viewModelScope.launch {
            val isCorrect = correctOption.isNotEmpty() && chosenOption == correctOption
            progressStore.recordMcqAnswer(mcqId, chosenOption, isCorrect)
        }
    }

    fun resetChapterMcqs(mcqIds: Collection<String>) {
        viewModelScope.launch {
            progressStore.clearChapterMcqAnswers(mcqIds)
        }
    }

    fun toggleBookmarkItem(bookmarkKey: String) {
        viewModelScope.launch {
            progressStore.toggleBookmarkItem(bookmarkKey)
        }
    }

    fun toggleChapterBookmark(chapterId: String) {
        viewModelScope.launch {
            progressStore.toggleChapterBookmark(chapterId)
        }
    }

    fun toggleChapterCompleted(chapterId: String) {
        viewModelScope.launch {
            progressStore.toggleChapterCompleted(chapterId)
        }
    }

    fun updateLastRead(chapterId: String, section: StudySection) {
        viewModelScope.launch {
            progressStore.updateLastRead(chapterId, section)
        }
    }

    fun setPracticeMode(enabled: Boolean) {
        viewModelScope.launch {
            progressStore.setPracticeMode(enabled)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    override fun onCleared() {
        super.onCleared()
        pdfRenderer.close()
    }
}
