package cd.ensemble.katumbiquiz.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Difficulty levels, in unlock order. `label` is the exact value used in the JSON file. */
enum class Level(val label: String) {
    FACILE("Facile"), MOYEN("Moyen"), DIFFICILE("Difficile");

    companion object {
        fun fromLabel(s: String): Level =
            entries.firstOrNull { it.label.equals(s.trim(), ignoreCase = true) } ?: FACILE
    }
}

/** One question exactly as stored in assets/katumbi_quiz_questions.json. */
@Serializable
data class Question(
    val id: Int,
    val niveau: String,
    val categorie: String,
    val theme: String? = null,
    val question: String,
    val reponses: List<String>,
    @SerialName("bonne_reponse") val bonneReponse: Int,
    val explication: String,
    val source: String? = null,
) {
    val level: Level get() = Level.fromLabel(niveau)
}

@Serializable
data class QuestionBank(
    val titre: String = "",
    @SerialName("nombre_questions") val nombreQuestions: Int = 0,
    val niveaux: List<String> = emptyList(),
    val categories: List<String> = emptyList(),
    val questions: List<Question>,
) {
    /** Categories in the order given by the file, followed by any extra ones found in the questions. */
    val orderedCategories: List<String>
        get() = (categories + questions.map { it.categorie }).distinct()

    fun themesOf(category: String): List<String> =
        questions.filter { it.categorie == category }.mapNotNull { it.theme?.takeIf(String::isNotBlank) }
            .distinct().sorted()

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        /** Parses and validates the bank; invalid questions are skipped so a bad edit cannot crash the app. */
        fun parse(text: String): QuestionBank {
            val bank = json.decodeFromString(serializer(), text)
            val valid = bank.questions.filter { q ->
                q.question.isNotBlank() && q.reponses.size >= 2 &&
                    q.bonneReponse in q.reponses.indices && q.reponses.all { it.isNotBlank() }
            }.distinctBy { it.id }
            return bank.copy(questions = valid)
        }
    }
}

/** Short display name for a category, e.g. "Pilier 1" for "Pilier 1 – Transformations institutionnelles". */
fun shortCategory(c: String): String = c.substringBefore(" – ").trim()

/** Long part of a category name, e.g. "Transformations institutionnelles". */
fun categorySubtitle(c: String): String = if (" – " in c) c.substringAfter(" – ").trim() else ""
