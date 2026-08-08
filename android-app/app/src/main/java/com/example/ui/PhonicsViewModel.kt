package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.LanguageMode
import com.example.model.PhonicsCategory
import com.example.model.PhonicsItem
import com.example.model.PhonicsRepository
import com.example.tts.PhonicsSpeechEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

data class QuizState(
    val isActive: Boolean = false,
    val currentTargetItem: PhonicsItem? = null,
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val feedbackMessage: String? = null,
    val isSuccess: Boolean? = null
)

class PhonicsViewModel(application: Application) : AndroidViewModel(application) {

    val speechEngine = PhonicsSpeechEngine(application, viewModelScope)

    private val _languageMode = MutableStateFlow(LanguageMode.ENGLISH)
    val languageMode: StateFlow<LanguageMode> = _languageMode.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _selectedCategoryIndex = MutableStateFlow(0)
    val selectedCategoryIndex: StateFlow<Int> = _selectedCategoryIndex.asStateFlow()

    private val _quizState = MutableStateFlow(QuizState())
    val quizState: StateFlow<QuizState> = _quizState.asStateFlow()

    val categories: List<PhonicsCategory> = PhonicsRepository.categories

    fun setLanguageMode(mode: LanguageMode) {
        _languageMode.value = mode
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(index: Int) {
        _selectedCategoryIndex.value = index
    }

    fun toggleFavorite(itemId: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(itemId)) {
            current.remove(itemId)
        } else {
            current.add(itemId)
        }
        _favorites.value = current
    }

    fun playSound(item: PhonicsItem) {
        speechEngine.speakItem(item, _languageMode.value)
    }

    fun startQuiz() {
        val allItems = categories.flatMap { it.items }
        if (allItems.isNotEmpty()) {
            val target = allItems[Random.nextInt(allItems.size)]
            _quizState.value = QuizState(
                isActive = true,
                currentTargetItem = target,
                score = 0,
                totalQuestions = 0,
                feedbackMessage = null,
                isSuccess = null
            )
            // Play target sound automatically
            speechEngine.speakItem(target, _languageMode.value)
        }
    }

    fun replayQuizTargetSound() {
        _quizState.value.currentTargetItem?.let { target ->
            speechEngine.speakItem(target, _languageMode.value)
        }
    }

    fun answerQuiz(selectedItem: PhonicsItem) {
        val current = _quizState.value
        if (!current.isActive || current.currentTargetItem == null) return

        val isCorrect = selectedItem.id == current.currentTargetItem.id
        val newScore = if (isCorrect) current.score + 1 else current.score
        val newTotal = current.totalQuestions + 1

        val feedback = if (isCorrect) {
            "🎉 Excellent! '${selectedItem.text}' is correct!"
        } else {
            "Try again! You picked '${selectedItem.text}'."
        }

        _quizState.value = current.copy(
            score = newScore,
            totalQuestions = newTotal,
            feedbackMessage = feedback,
            isSuccess = isCorrect
        )

        if (isCorrect) {
            // Pick next target after short delay
            viewModelScope.launch {
                kotlinx.coroutines.delay(1200)
                nextQuizQuestion()
            }
        }
    }

    private fun nextQuizQuestion() {
        val allItems = categories.flatMap { it.items }
        if (allItems.isNotEmpty()) {
            val nextTarget = allItems[Random.nextInt(allItems.size)]
            val current = _quizState.value
            _quizState.value = current.copy(
                currentTargetItem = nextTarget,
                feedbackMessage = null,
                isSuccess = null
            )
            speechEngine.speakItem(nextTarget, _languageMode.value)
        }
    }

    fun closeQuiz() {
        _quizState.value = QuizState(isActive = false)
        speechEngine.stop()
    }

    override fun onCleared() {
        super.onCleared()
        speechEngine.shutdown()
    }
}
