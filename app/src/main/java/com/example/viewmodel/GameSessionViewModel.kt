package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioController
import com.example.curriculum.AppStrings
import com.example.curriculum.CurriculumEngine
import com.example.curriculum.SafariQuestion
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.GameId
import com.example.data.GradeLevel
import com.example.data.RoundSaveOutcome
import com.example.data.SafariRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameSessionState(
    val gameId: GameId = GameId.MANGO_MATH,
    val gradeLevel: GradeLevel = GradeLevel.BRIDGE_TO_CLASS_2,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val profileId: Long = -1L,
    val explorerName: String = "Aarav Yadav",
    val buddy: AnimalBuddy = AnimalBuddy.LION,
    val questions: List<SafariQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val wrongChoicesThisQuestion: Set<String> = emptySet(),
    val builtTileIndices: List<Int> = emptyList(),
    val hadMistakeOnCurrent: Boolean = false,
    val firstTryCorrectCount: Int = 0,
    val isQuestionSolved: Boolean = false,
    val showHint: Boolean = false,
    val feedbackMessage: String = "",
    val isCompleted: Boolean = false,
    val saveOutcome: RoundSaveOutcome? = null,
    val countedItems: Int = 0,
    val tappedBasketIndices: Set<Int> = emptySet()
) {
    val currentQuestion: SafariQuestion?
        get() = questions.getOrNull(currentIndex)

    val totalQuestions: Int
        get() = questions.size
}

class GameSessionViewModel(
    private val repository: SafariRepository,
    private val audio: AudioController
) : ViewModel() {

    private val _state = MutableStateFlow(GameSessionState())
    val state: StateFlow<GameSessionState> = _state.asStateFlow()

    fun startSession(
        gameId: GameId,
        gradeLevel: GradeLevel,
        language: AppLanguage,
        profileId: Long,
        explorerName: String,
        buddy: AnimalBuddy
    ) {
        audio.setLanguage(language)
        val questions = CurriculumEngine.generateRound(gameId, gradeLevel, language)
        _state.value = GameSessionState(
            gameId = gameId,
            gradeLevel = gradeLevel,
            language = language,
            profileId = profileId,
            explorerName = explorerName,
            buddy = buddy,
            questions = questions,
            currentIndex = 0
        )
        questions.firstOrNull()?.let { first ->
            audio.speak(first.spokenPrompt)
        }
    }

    fun repeatPrompt() {
        val q = _state.value.currentQuestion ?: return
        audio.playTapPop()
        audio.speak(q.spokenPrompt)
    }

    fun toggleCountedMango() {
        audio.playTapPop()
        _state.update { it.copy(countedItems = it.countedItems + 1) }
    }

    fun tapMultiplyBasket(basketIndex: Int) {
        val current = _state.value
        val q = current.currentQuestion as? SafariQuestion.MultiplySafari ?: return
        audio.playTapPop()
        val updated = current.tappedBasketIndices + basketIndex
        _state.update { it.copy(tappedBasketIndices = updated) }
        val skipValue = updated.size * q.perGroup
        audio.speak(skipValue.toString())
    }

    fun submitSingleChoice(choiceText: String) {
        val current = _state.value
        val question = current.currentQuestion ?: return
        if (current.isQuestionSolved || current.isCompleted) return

        val isCorrect = when (question) {
            is SafariQuestion.MangoMath -> choiceText == question.correctAnswer.toString()
            is SafariQuestion.MultiplySafari -> choiceText == question.correctAnswer.toString()
            is SafariQuestion.RiverHop -> choiceText == question.correctAnswer.toString()
            is SafariQuestion.SightWordCatch -> choiceText == question.targetWord
            else -> false
        }

        if (isCorrect) {
            handleCorrectAnswer()
        } else {
            handleWrongAttempt(choiceText)
        }
    }

    fun tapTileChoice(tileIndex: Int) {
        val current = _state.value
        val question = current.currentQuestion ?: return
        if (current.isQuestionSolved || current.isCompleted) return
        if (tileIndex in current.builtTileIndices) return

        audio.playTapPop()
        val updatedIndices = current.builtTileIndices + tileIndex

        when (question) {
            is SafariQuestion.ParrotPhonics -> {
                val chosenTile = question.tileChoices.getOrNull(tileIndex) ?: return
                if (updatedIndices.size == 1) {
                    audio.speak(chosenTile, interrupt = false)
                }
                _state.update { it.copy(builtTileIndices = updatedIndices, feedbackMessage = "") }

                if (updatedIndices.size == question.phonemeParts.size) {
                    val builtParts = updatedIndices.map { question.tileChoices[it] }
                    if (builtParts == question.phonemeParts) {
                        val cheers = AppStrings.cheers(current.language)
                        handleCorrectAnswer(spokenOverride = "${question.targetWord}! ${cheers.random()}")
                    } else {
                        viewModelScope.launch {
                            handleWrongAttempt(builtParts.joinToString(""))
                            delay(550)
                            _state.update { it.copy(builtTileIndices = emptyList()) }
                        }
                    }
                }
            }

            is SafariQuestion.SentenceBuilder -> {
                val chosenWord = question.scrambledWords.getOrNull(tileIndex) ?: return
                _state.update { it.copy(builtTileIndices = updatedIndices, feedbackMessage = "") }

                if (updatedIndices.size == question.orderedWords.size) {
                    val builtWords = updatedIndices.map { question.scrambledWords[it] }
                    if (builtWords == question.orderedWords) {
                        val cheers = AppStrings.cheers(current.language)
                        handleCorrectAnswer(spokenOverride = "${question.fullSentence} ${cheers.random()}")
                    } else {
                        viewModelScope.launch {
                            handleWrongAttempt(chosenWord)
                            delay(650)
                            _state.update { it.copy(builtTileIndices = emptyList()) }
                        }
                    }
                }
            }

            else -> Unit
        }
    }

    fun removeLastBuiltTile() {
        val current = _state.value
        if (current.isQuestionSolved || current.builtTileIndices.isEmpty()) return
        audio.playTapPop()
        _state.update {
            it.copy(
                builtTileIndices = it.builtTileIndices.dropLast(1),
                feedbackMessage = ""
            )
        }
    }

    fun clearBuiltTiles() {
        val current = _state.value
        if (current.isQuestionSolved || current.builtTileIndices.isEmpty()) return
        audio.playTapPop()
        _state.update { it.copy(builtTileIndices = emptyList(), feedbackMessage = "") }
    }

    private fun handleWrongAttempt(key: String) {
        audio.playTryAgainBoop()
        val current = _state.value
        val q = current.currentQuestion
        val prefix = if (current.language == AppLanguage.NEPALI) "फेरि कोसिस गरौँ! " else "Almost! "
        _state.update {
            it.copy(
                wrongChoicesThisQuestion = it.wrongChoicesThisQuestion + key,
                hadMistakeOnCurrent = true,
                showHint = true,
                feedbackMessage = q?.hintText ?: prefix
            )
        }
        q?.hintText?.let { audio.speak("$prefix$it") }
    }

    private fun handleCorrectAnswer(spokenOverride: String? = null) {
        audio.playCorrectChime()
        val current = _state.value
        val cheers = AppStrings.cheers(current.language)
        val chosenCheer = cheers.random()
        val cheer = spokenOverride ?: "$chosenCheer ${current.buddy.localizedCheer(current.language)}"
        audio.speak(cheer)

        val updatedFirstTry = if (!current.hadMistakeOnCurrent) {
            current.firstTryCorrectCount + 1
        } else {
            current.firstTryCorrectCount
        }

        _state.update {
            it.copy(
                isQuestionSolved = true,
                firstTryCorrectCount = updatedFirstTry,
                feedbackMessage = "$chosenCheer ${current.explorerName.split(" ").first()}"
            )
        }

        viewModelScope.launch {
            delay(1150)
            advanceToNextOrFinish()
        }
    }

    private suspend fun advanceToNextOrFinish() {
        val current = _state.value
        val nextIndex = current.currentIndex + 1
        if (nextIndex < current.questions.size) {
            val nextQuestion = current.questions[nextIndex]
            _state.update {
                it.copy(
                    currentIndex = nextIndex,
                    wrongChoicesThisQuestion = emptySet(),
                    builtTileIndices = emptyList(),
                    hadMistakeOnCurrent = false,
                    isQuestionSolved = false,
                    showHint = false,
                    feedbackMessage = "",
                    countedItems = 0,
                    tappedBasketIndices = emptySet()
                )
            }
            audio.speak(nextQuestion.spokenPrompt)
        } else {
            val outcome = if (current.profileId > 0L) {
                repository.recordRoundResult(
                    profileId = current.profileId,
                    gameId = current.gameId,
                    gradeLevel = current.gradeLevel,
                    correctCount = current.firstTryCorrectCount,
                    totalQuestions = current.questions.size
                )
            } else {
                RoundSaveOutcome(starsEarned = 3, newlyUnlockedStickers = emptyList())
            }
            audio.playCelebrationFanfare()
            val doneSpeech = if (current.language == AppLanguage.NEPALI) {
                "बधाई छ ${current.explorerName}! तिमीले ${outcome.starsEarned} सुनौला तारा जित्यौ!"
            } else {
                "Hooray ${current.explorerName}! You earned ${outcome.starsEarned} golden stars!"
            }
            audio.speak(doneSpeech)
            _state.update {
                it.copy(
                    isCompleted = true,
                    saveOutcome = outcome
                )
            }
        }
    }
}
