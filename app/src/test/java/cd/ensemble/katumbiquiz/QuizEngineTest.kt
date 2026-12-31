package cd.ensemble.katumbiquiz

import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.QuestionBank
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.domain.QuizEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class QuizEngineTest {
    private val bank: QuestionBank by lazy {
        QuestionBank.parse(File("src/main/assets/katumbi_quiz_questions.json").readText())
    }

    @Test fun loadsAllQuestions() {
        assertEquals(836, bank.questions.size)
        assertEquals(836, bank.questions.map { it.id }.toSet().size)
        assertEquals(5, bank.orderedCategories.size)
        bank.questions.forEach { q ->
            assertTrue("answers ${q.id}", q.reponses.size in 2..4)
            assertTrue("correct ${q.id}", q.bonneReponse in q.reponses.indices)
            assertTrue("explication ${q.id}", q.explication.isNotBlank())
        }
    }

    @Test fun filterByLevelAndCategory() {
        val all = Level.entries.toSet()
        val facile = QuizEngine.filter(bank.questions, QuizConfig(level = Level.FACILE), all)
        assertTrue(facile.isNotEmpty() && facile.all { it.level == Level.FACILE })
        val c = bank.orderedCategories.first()
        val one = QuizEngine.filter(bank.questions, QuizConfig(level = null, categories = setOf(c)), all)
        assertEquals(bank.questions.count { it.categorie == c }, one.size)
        val locked = QuizEngine.filter(bank.questions, QuizConfig(level = null), setOf(Level.FACILE))
        assertTrue(locked.all { it.level == Level.FACILE })
    }

    @Test fun pickCountsAndUnseenFirst() {
        val pool = bank.questions
        for (n in QuizEngine.COUNTS) {
            val p = QuizEngine.pick(pool, n, emptyMap())
            assertEquals(if (n == 0) pool.size else n, p.size)
            assertEquals(p.size, p.map { it.id }.toSet().size)
        }
        val seen = pool.drop(10).associate { it.id to 1L }
        val p = QuizEngine.pick(pool, 10, seen)
        assertEquals(pool.take(10).map { it.id }.toSet(), p.map { it.id }.toSet())
    }

    @Test fun shuffleKeepsCorrectAnswer() {
        val r = Random(3)
        bank.questions.forEach { q ->
            val pq = QuizEngine.shuffleAnswers(q, r)
            assertEquals(q.reponses[q.bonneReponse], pq.answers[pq.correctIndex])
            assertEquals(q.reponses.toSet(), pq.answers.toSet())
        }
    }

    @Test fun dailyIsStableAndSpread() {
        val a = QuizEngine.daily(bank.questions, bank.orderedCategories, 20261210)
        val b = QuizEngine.daily(bank.questions, bank.orderedCategories, 20261210)
        assertEquals(10, a.size)
        assertEquals(a.map { it.id }, b.map { it.id })
        assertEquals(5, a.map { it.categorie }.toSet().size)
    }

    @Test fun unlockRules() {
        assertEquals(Level.MOYEN, QuizEngine.unlockAfter(Level.FACILE, Level.FACILE, 7, 10))
        assertEquals(Level.FACILE, QuizEngine.unlockAfter(Level.FACILE, Level.FACILE, 6, 10))
        assertEquals(Level.FACILE, QuizEngine.unlockAfter(Level.FACILE, Level.FACILE, 4, 4))
        assertEquals(Level.FACILE, QuizEngine.unlockAfter(Level.FACILE, null, 10, 10))
        assertEquals(Level.DIFFICILE, QuizEngine.unlockAfter(Level.DIFFICILE, Level.DIFFICILE, 10, 10))
    }
}
