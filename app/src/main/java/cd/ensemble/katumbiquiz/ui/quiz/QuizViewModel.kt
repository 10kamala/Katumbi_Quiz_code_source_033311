package cd.ensemble.katumbiquiz.ui.quiz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cd.ensemble.katumbiquiz.AnswerResult
import cd.ensemble.katumbiquiz.GameResult
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.GameEntity
import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.domain.GameKind
import cd.ensemble.katumbiquiz.domain.Mode
import cd.ensemble.katumbiquiz.domain.PlayQuestion
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.domain.QuizEngine
import cd.ensemble.katumbiquiz.util.today
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class QuizViewModel(private val app: KatumbiApp) : ViewModel() {
    val config: QuizConfig = app.pendingConfig ?: QuizConfig()

    var questions by mutableStateOf<List<PlayQuestion>>(emptyList()); private set
    var loading by mutableStateOf(true); private set
    var index by mutableIntStateOf(0); private set
    /** Answer chosen for the current question (null = none yet, -1 = time out). */
    var chosen by mutableStateOf<Int?>(null); private set
    var secondsLeft by mutableIntStateOf(config.timerSeconds); private set
    var finished by mutableStateOf(false); private set

    private val answers = mutableListOf<AnswerResult>()
    private var timerJob: Job? = null
    private val startedAt = System.currentTimeMillis()

    val current: PlayQuestion? get() = questions.getOrNull(index)
    val answered: Boolean get() = chosen != null
    val isTraining: Boolean get() = config.mode == Mode.TRAINING
    val correctSoFar: Int get() = answers.count { it.correct }

    init {
        viewModelScope.launch {
            val bank = app.bank
            val list = if (config.fixedQuestionIds != null) {
                val byId = bank.questions.associateBy { it.id }
                config.fixedQuestionIds.mapNotNull { byId[it] }
            } else {
                val s = app.settings.settings.first()
                val allowed = Level.entries.filter { s.isUnlocked(it) }.toSet()
                val pool = QuizEngine.filter(bank.questions, config, allowed)
                val lastSeen = app.db.dao().seen().associate { it.questionId to it.lastSeen }
                QuizEngine.pick(pool, config.count, lastSeen)
            }
            questions = list.map { QuizEngine.shuffleAnswers(it) }
            loading = false
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        if (config.timerSeconds <= 0 || current == null) return
        secondsLeft = config.timerSeconds
        timerJob = viewModelScope.launch {
            while (secondsLeft > 0 && chosen == null) {
                delay(1000)
                if (chosen != null) break
                secondsLeft -= 1
                if (secondsLeft in 1..3) app.feedback.tick()
            }
            if (chosen == null) answer(-1)
        }
    }

    /** Records the answer to the current question. -1 means the time ran out. */
    fun answer(i: Int) {
        val q = current ?: return
        if (chosen != null) return
        timerJob?.cancel()
        chosen = i
        val ok = i == q.correctIndex
        answers += AnswerResult(q, if (i >= 0) i else null, ok)
        if (isTraining) { if (ok) app.feedback.correct() else app.feedback.wrong() }
        else if (i < 0) next() // exam: time out moves on directly
    }

    fun next() {
        if (index + 1 < questions.size) {
            index += 1
            chosen = null
            startTimer()
        } else finish()
    }

    private fun finish() {
        if (finished) return
        timerJob?.cancel()
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val dao = app.db.dao()
            val correct = answers.count { it.correct }
            val total = answers.size
            val levelLabel = config.level?.label ?: "Tous niveaux"
            val catLabel = when {
                config.kind == GameKind.DAILY -> "Défi du jour"
                config.kind == GameKind.QUICK -> "Partie rapide"
                config.kind == GameKind.ERRORS -> "Mes erreurs"
                config.categories.isEmpty() -> "Toutes les catégories"
                else -> config.categories.joinToString(", ") { shortCategory(it) }
            }
            dao.insertGame(
                GameEntity(
                    playedAt = now, kind = config.kind.name, mode = config.mode.name, levelLabel = levelLabel,
                    categoriesLabel = catLabel, total = total, correct = correct, durationMs = now - startedAt,
                )
            )
            dao.recordAnswers(answers.map { it.play.question.id to it.correct }, now)

            // Level progression (only normal games played on a single level count)
            val s = app.settings.settings.first()
            var unlockedMsg: String? = null
            if (config.kind == GameKind.NORMAL && !s.unlockAll) {
                val newLevel = QuizEngine.unlockAfter(s.unlocked, config.level, correct, total)
                if (newLevel != s.unlocked) {
                    app.settings.setUnlocked(newLevel)
                    unlockedMsg = "Bravo ! Le niveau ${newLevel.label} est débloqué."
                }
            }
            if (config.kind == GameKind.DAILY) app.settings.setDailyDone(today(), correct)

            app.lastResult = GameResult(config, answers.toList(), now - startedAt, unlockedMsg)
            finished = true
        }
    }

    override fun onCleared() { timerJob?.cancel() }
}
