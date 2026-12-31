package cd.ensemble.katumbiquiz

import android.app.Application
import cd.ensemble.katumbiquiz.data.AppDatabase
import cd.ensemble.katumbiquiz.data.QuestionBank
import cd.ensemble.katumbiquiz.data.SettingsRepository
import cd.ensemble.katumbiquiz.domain.PlayQuestion
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.util.Feedback

/** Result of one answered question, kept in memory for the results screen. */
data class AnswerResult(val play: PlayQuestion, val chosen: Int?, val correct: Boolean)

/** Finished game shown on the results screen. */
data class GameResult(
    val config: QuizConfig,
    val answers: List<AnswerResult>,
    val durationMs: Long,
    val newlyUnlocked: String? = null,
) {
    val correct get() = answers.count { it.correct }
    val total get() = answers.size
}

/** Simple service locator: one instance of each repository for the whole app. */
class KatumbiApp : Application() {
    val bank: QuestionBank by lazy {
        QuestionBank.parse(assets.open("katumbi_quiz_questions.json").bufferedReader(Charsets.UTF_8).use { it.readText() })
    }
    val db by lazy { AppDatabase.create(this) }
    val settings by lazy { SettingsRepository(this) }
    val feedback by lazy { Feedback(this) }

    /** Game being prepared or played, and the last result (shared between screens). */
    var pendingConfig: QuizConfig? = null
    var lastResult: GameResult? = null
}
