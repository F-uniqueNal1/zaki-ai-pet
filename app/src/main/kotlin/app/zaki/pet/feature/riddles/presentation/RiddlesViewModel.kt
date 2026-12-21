package app.zaki.pet.feature.riddles.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.zaki.pet.core.model.PetPersonality
import app.zaki.pet.feature.ai.AiLanguage
import app.zaki.pet.feature.ai.AiPolicy
import app.zaki.pet.feature.game.domain.Achievement
import app.zaki.pet.feature.game.domain.GameRepository
import app.zaki.pet.feature.game.domain.GrowthStage
import app.zaki.pet.feature.game.domain.TokenAward
import app.zaki.pet.feature.game.domain.TokenSource
import app.zaki.pet.feature.riddles.domain.RiddleAnswerEvaluation
import app.zaki.pet.feature.riddles.domain.RiddleCategory
import app.zaki.pet.feature.riddles.domain.RiddleProvider
import app.zaki.pet.feature.riddles.domain.RiddleQuestion
import app.zaki.pet.feature.riddles.domain.RiddleRequest
import app.zaki.pet.feature.riddles.domain.RiddleSessionRules
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RiddleRewardStatus {
    GRANTED,
    PARTIAL,
    DAILY_CAP,
    BALANCE_LIMIT
}

data class RiddleUiState(
    val isLoading: Boolean = true,
    val language: AiLanguage = AiLanguage.EN,
    val category: RiddleCategory = RiddleCategory.RIDDLE,
    val question: RiddleQuestion? = null,
    val questionNumber: Int = 1,
    val selectedIndex: Int? = null,
    val answered: Boolean = false,
    val correctIndex: Int? = null,
    val rewardStatus: RiddleRewardStatus? = null,
    val rewardTokens: Int = 0,
    val unlockedAchievement: Achievement? = null,
    val correctCount: Int = 0,
    val totalAnswered: Int = 0
) {
    val isCorrect: Boolean
        get() = answered && selectedIndex != null && selectedIndex == correctIndex
}

@HiltViewModel
class RiddlesViewModel @Inject constructor(
    private val riddleProvider: RiddleProvider,
    private val gameRepository: GameRepository,
    private val aiPolicy: AiPolicy
) : ViewModel() {

    private val _uiState = MutableStateFlow(RiddleUiState())
    val uiState: StateFlow<RiddleUiState> = _uiState.asStateFlow()

    private val seenIds = mutableMapOf<RiddleCategory, MutableSet<String>>()
    private var loadJob: Job? = null
    private var stage: GrowthStage = GrowthStage.KID
    private var personality: PetPersonality = PetPersonality.FUNNY

    init {
        loadQuestion(resetProgress = false, advanceNumber = false)
    }

    fun updateContext(stage: GrowthStage, personality: PetPersonality) {
        if (this.stage == stage && this.personality == personality) return
        this.stage = stage
        this.personality = personality
        val state = _uiState.value
        if (!state.answered && state.totalAnswered == 0) {
            loadQuestion(category = state.category, resetProgress = false, advanceNumber = false)
        }
    }

    fun selectCategory(category: RiddleCategory) {
        if (_uiState.value.category == category) return
        loadQuestion(category = category, resetProgress = false)
    }

    fun selectAnswer(index: Int) {
        val state = _uiState.value
        val question = state.question ?: return
        if (state.answered || index !in question.options.indices) return
        val evaluation = RiddleSessionRules.evaluate(question, index)
        val correct = evaluation is RiddleAnswerEvaluation.Correct
        _uiState.update { current ->
            current.copy(
                selectedIndex = index,
                answered = true,
                correctIndex = question.correctIndex,
                correctCount = current.correctCount + if (correct) 1 else 0,
                totalAnswered = current.totalAnswered + 1
            )
        }
        if (evaluation is RiddleAnswerEvaluation.Correct) {
            viewModelScope.launch {
                val award = gameRepository.earnTokens(TokenSource.RIDDLE, evaluation.rewardTokens)
                val status = when (award) {
                    is TokenAward.Granted -> {
                        if (award.capped) RiddleRewardStatus.PARTIAL else RiddleRewardStatus.GRANTED
                    }
                    is TokenAward.CapReached -> RiddleRewardStatus.DAILY_CAP
                    TokenAward.BalanceLimitReached -> RiddleRewardStatus.BALANCE_LIMIT
                    TokenAward.InvalidAmount -> RiddleRewardStatus.PARTIAL
                }
                val granted = (award as? TokenAward.Granted)?.tokens ?: 0
                val achievement = if (question.category == RiddleCategory.RIDDLE) {
                    Achievement.RIDDLE_SOLVER
                } else {
                    Achievement.TRIVIA_MASTER
                }
                val unlocked = if (gameRepository.unlockAchievement(achievement)) achievement else null
                _uiState.update { current ->
                    current.copy(
                        rewardStatus = status,
                        rewardTokens = granted,
                        unlockedAchievement = unlocked
                    )
                }
            }
        }
    }

    fun nextQuestion() {
        loadQuestion(category = _uiState.value.category, resetProgress = false)
    }

    private fun loadQuestion(
        category: RiddleCategory = _uiState.value.category,
        resetProgress: Boolean,
        advanceNumber: Boolean = true
    ) {
        loadJob?.cancel()
        val previous = _uiState.value
        _uiState.value = RiddleUiState(
            isLoading = true,
            language = previous.language,
            category = category,
            questionNumber = when {
                resetProgress -> 1
                advanceNumber -> previous.questionNumber + 1
                else -> previous.questionNumber
            },
            correctCount = if (resetProgress) 0 else previous.correctCount,
            totalAnswered = if (resetProgress) 0 else previous.totalAnswered
        )
        loadJob = viewModelScope.launch {
            val language = aiPolicy.language()
            val seen = seenIds.getOrPut(category) { mutableSetOf() }
            val request = RiddleRequest(
                category = category,
                language = language,
                stage = stage,
                personality = personality,
                excludeIds = seen.toSet()
            )
            val question = riddleProvider.nextQuestion(request)
            if (question.id in seen) seen.clear()
            seen += question.id
            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    language = language,
                    question = question
                )
            }
        }
    }
}
