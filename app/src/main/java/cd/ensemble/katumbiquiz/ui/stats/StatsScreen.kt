package cd.ensemble.katumbiquiz.ui.stats

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.domain.QuizEngine
import cd.ensemble.katumbiquiz.ui.components.CategoryBadge
import cd.ensemble.katumbiquiz.ui.components.EmptyNote
import cd.ensemble.katumbiquiz.ui.components.GradientScreen
import cd.ensemble.katumbiquiz.ui.components.ProgressBarLine
import cd.ensemble.katumbiquiz.ui.components.SectionCard
import cd.ensemble.katumbiquiz.ui.components.categoryColor
import cd.ensemble.katumbiquiz.ui.components.levelColor
import cd.ensemble.katumbiquiz.ui.theme.KColors
import cd.ensemble.katumbiquiz.util.formatDate
import cd.ensemble.katumbiquiz.util.formatDuration

@Composable
fun StatsScreen(app: KatumbiApp, nav: NavHostController) {
    val dao = remember { app.db.dao() }
    val games by dao.games().collectAsState(initial = emptyList())
    val seen by dao.seenFlow().collectAsState(initial = emptyList())
    val bank = app.bank
    val byId = remember(bank) { bank.questions.associateBy { it.id } }
    val track = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)

    GradientScreen("Statistiques", onBack = { nav.popBackStack() }) {
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { Spacer(Modifier.size(4.dp)) }
            item {
                val answered = games.sumOf { it.total }
                val correct = games.sumOf { it.correct }
                val best = games.filter { it.total >= 5 }.maxOfOrNull { QuizEngine.percent(it.correct, it.total) }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Parties", "${games.size}", Modifier.weight(1f))
                    StatTile("Moyenne", if (answered == 0) "–" else "${QuizEngine.percent(correct, answered)} %", Modifier.weight(1f))
                    StatTile("Meilleur", best?.let { "$it %" } ?: "–", Modifier.weight(1f))
                }
            }
            item {
                SectionCard("Progression dans la banque") {
                    val n = seen.size; val total = bank.questions.size
                    Text("$n questions découvertes sur $total", style = MaterialTheme.typography.bodyLarge)
                    ProgressBarLine(n / total.toFloat().coerceAtLeast(1f), Modifier.fillMaxWidth(), KColors.Sky, track)
                }
            }
            item {
                SectionCard("Réussite par pilier") {
                    bank.orderedCategories.forEachIndexed { i, c ->
                        val rows = seen.filter { byId[it.questionId]?.categorie == c }
                        RateRow(
                            label = shortCategory(c), rows.sumOf { it.timesCorrect }, rows.sumOf { it.timesSeen },
                            color = categoryColor(i), track = track, leading = { CategoryBadge(i, 32.dp) }
                        )
                    }
                }
            }
            item {
                SectionCard("Réussite par niveau") {
                    Level.entries.forEach { l ->
                        val rows = seen.filter { byId[it.questionId]?.level == l }
                        RateRow(l.label, rows.sumOf { it.timesCorrect }, rows.sumOf { it.timesSeen }, levelColor(l.label), track)
                    }
                }
            }
            item { Text("Historique", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground) }
            if (games.isEmpty()) item { EmptyNote("Aucune partie jouée pour l'instant. Lance une partie pour voir tes statistiques !") }
            items(games, key = { it.id }) { g ->
                val pct = QuizEngine.percent(g.correct, g.total)
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(g.categoriesLabel, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                            Text(
                                "${formatDate(g.playedAt)} · ${g.levelLabel} · ${if (g.mode == "EXAM") "Examen" else "Entraînement"} · ${formatDuration(g.durationMs)}",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            "${g.correct}/${g.total}\n$pct %", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold,
                            color = when { pct >= 80 -> KColors.Green; pct >= 50 -> Color(0xFFF29E1F); else -> KColors.Red }
                        )
                    }
                }
            }
            item { Spacer(Modifier.size(20.dp)) }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(20.dp), color = KColors.DeepBlue) {
        Column(Modifier.padding(vertical = 16.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, color = KColors.Yellow, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
private fun RateRow(label: String, correct: Int, seen: Int, color: Color, track: Color, leading: (@Composable () -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (leading != null) { leading(); Spacer(Modifier.size(10.dp)) }
        Column(Modifier.weight(1f)) {
            Row {
                Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Text(if (seen == 0) "–" else "${QuizEngine.percent(correct, seen)} %", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            }
            ProgressBarLine(if (seen == 0) 0f else correct / seen.toFloat(), Modifier.fillMaxWidth().padding(top = 4.dp), color, track)
        }
    }
}
