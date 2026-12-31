package cd.ensemble.katumbiquiz.domain

import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.Question
import kotlin.random.Random

enum class Mode { TRAINING, EXAM }
enum class GameKind { NORMAL, QUICK, DAILY, ERRORS }

/** Everything chosen on the "Nouvelle partie" screen. Empty sets mean "all". */
data class QuizConfig(
    val categories: Set<String> = emptySet(),
    val themes: Set<String> = emptySet(),
    /** null = "Tous niveaux" (all unlocked levels). */
    val level: Level? = Level.FACILE,
    /** 0 = all questions of the selection. */
    val count: Int = 10,
    /** 0 = no timer. */
    val timerSeconds: Int = 0,
    val mode: Mode = Mode.TRAINING,
    val kind: GameKind = GameKind.NORMAL,
    /** Explicit question list (daily challenge, replay of errors). Overrides the filters. */
    val fixedQuestionIds: List<Int>? = null,
)

/** A question ready to be played: answers shuffled, correct index remapped. */
data class PlayQuestion(val question: Question, val answers: List<String>, val correctIndex: Int)

object QuizEngine {
    val COUNTS = listOf(5, 10, 15, 20, 30, 50, 100, 0) // 0 = "Toutes"

    /** Questions matching categories, themes and level. `allowedLevels` restricts "Tous niveaux" to unlocked levels. */
    fun filter(all: List<Question>, cfg: QuizConfig, allowedLevels: Set<Level>): List<Question> =
        all.filter { q ->
            (cfg.categories.isEmpty() || q.categorie in cfg.categories) &&
                (cfg.themes.isEmpty() || q.theme in cfg.themes) &&
                (if (cfg.level != null) q.level == cfg.level else q.level in allowedLevels)
        }

    /**
     * Draws `count` questions (0 = all) from the pool. Questions never seen come first, then the ones
     * seen longest ago, so recent questions are not repeated while new ones remain. Order is then shuffled.
     */
    fun pick(pool: List<Question>, count: Int, lastSeen: Map<Int, Long>, random: Random = Random.Default): List<Question> {
        val n = if (count <= 0) pool.size else minOf(count, pool.size)
        val unseen = pool.filter { it.id !in lastSeen }.shuffled(random)
        val seen = pool.filter { it.id in lastSeen }.shuffled(random).sortedBy { lastSeen[it.id] }
        return (unseen + seen).take(n).shuffled(random)
    }

    /** Shuffles the answers of a question and keeps track of the correct one. */
    fun shuffleAnswers(q: Question, random: Random = Random.Default): PlayQuestion {
        val order = q.reponses.indices.shuffled(random)
        return PlayQuestion(q, order.map { q.reponses[it] }, order.indexOf(q.bonneReponse))
    }

    /** Ten questions that are the same for everyone on a given day (yyyyMMdd), spread over all categories. */
    fun daily(all: List<Question>, categories: List<String>, date: Int, size: Int = 10): List<Question> {
        val rnd = Random(date * 7919L + 17)
        val byCat = categories.associateWith { c -> all.filter { it.categorie == c }.shuffled(rnd).toMutableList() }
        val result = mutableListOf<Question>()
        while (result.size < size && byCat.values.any { it.isNotEmpty() }) {
            for (c in categories) {
                val l = byCat[c] ?: continue
                if (l.isNotEmpty() && result.size < size) result += l.removeAt(0)
            }
        }
        return result.shuffled(rnd)
    }

    fun percent(correct: Int, total: Int): Int = if (total == 0) 0 else Math.round(correct * 100f / total)

    /**
     * Level unlocked after a game. A game of at least 5 questions played on the highest unlocked level
     * with 70 % or more unlocks the next level.
     */
    fun unlockAfter(current: Level, played: Level?, correct: Int, total: Int): Level {
        if (played == null || played != current || total < 5) return current
        if (percent(correct, total) < 70) return current
        return Level.entries.getOrNull(current.ordinal + 1) ?: current
    }

    fun message(pct: Int): String = when {
        pct >= 90 -> "Excellent ! Tu maîtrises le projet de société."
        pct >= 70 -> "Très bien ! Encore un effort pour être incollable."
        pct >= 50 -> "Pas mal ! Relis les explications pour progresser."
        else -> "Continue ! Chaque partie te fait découvrir le projet."
    }
}
