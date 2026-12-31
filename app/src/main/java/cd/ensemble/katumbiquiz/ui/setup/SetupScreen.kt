package cd.ensemble.katumbiquiz.ui.setup

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.AppSettings
import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.categorySubtitle
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.domain.Mode
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.domain.QuizEngine
import cd.ensemble.katumbiquiz.ui.components.CategoryBadge
import cd.ensemble.katumbiquiz.ui.components.GradientScreen
import cd.ensemble.katumbiquiz.ui.components.PrimaryButton
import cd.ensemble.katumbiquiz.ui.components.SectionCard
import cd.ensemble.katumbiquiz.ui.components.levelColor
import cd.ensemble.katumbiquiz.ui.startGame
import cd.ensemble.katumbiquiz.ui.theme.KColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupScreen(app: KatumbiApp, nav: NavHostController) {
    val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val bank = app.bank
    val categories = remember { bank.orderedCategories }

    var selectedCats by remember { mutableStateOf(setOf<String>()) }      // empty = all
    var selectedThemes by remember { mutableStateOf(setOf<String>()) }
    var levelName by rememberSaveable { mutableStateOf(Level.FACILE.name) } // "ALL" = Tous niveaux
    var count by rememberSaveable { mutableIntStateOf(10) }
    var timer by rememberSaveable { mutableIntStateOf(0) }
    var modeName by rememberSaveable { mutableStateOf(Mode.TRAINING.name) }
    var confirmFewer by remember { mutableStateOf<Int?>(null) }

    val level: Level? = if (levelName == "ALL") null else Level.valueOf(levelName)
    val allowedLevels = Level.entries.filter { settings.isUnlocked(it) }.toSet()

    fun cfg() = QuizConfig(
        categories = selectedCats, themes = selectedThemes, level = level, count = count,
        timerSeconds = timer, mode = Mode.valueOf(modeName),
    )
    val available = QuizEngine.filter(bank.questions, cfg(), allowedLevels).size
    fun countAt(cats: Set<String>, lv: Level?) =
        QuizEngine.filter(bank.questions, QuizConfig(categories = cats, themes = selectedThemes, level = lv), allowedLevels).size

    GradientScreen(title = "Nouvelle partie", onBack = { nav.popBackStack() }) {
        Column(Modifier.fillMaxSize()) {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // ---- Level ----
                SectionCard("Niveau") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (lv in Level.entries) {
                            val unlocked = settings.isUnlocked(lv)
                            val n = countAt(selectedCats, lv)
                            LevelChip(
                                label = lv.label, selected = levelName == lv.name, enabled = unlocked && n > 0,
                                color = levelColor(lv.label), locked = !unlocked,
                            ) { levelName = lv.name }
                        }
                        LevelChip("Tous niveaux", levelName == "ALL", true, KColors.DeepBlue, false) { levelName = "ALL" }
                    }
                    val note = when {
                        !settings.isUnlocked(Level.MOYEN) -> "Obtiens 70 % ou plus sur une partie d'au moins 5 questions en Facile pour débloquer le niveau Moyen."
                        !settings.isUnlocked(Level.DIFFICILE) -> "Obtiens 70 % ou plus sur une partie d'au moins 5 questions en Moyen pour débloquer le niveau Difficile."
                        else -> null
                    }
                    if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (level == null) Text(
                        "« Tous niveaux » mélange les niveaux que tu as débloqués.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ---- Categories ----
                SectionCard("Catégories") {
                    CategoryCard(
                        index = -1, title = "Toutes les catégories", subtitle = "Les 4 piliers et la vue d'ensemble",
                        count = countAt(emptySet(), level), selected = selectedCats.isEmpty(), enabled = true,
                    ) { selectedCats = emptySet(); selectedThemes = emptySet() }
                    categories.forEachIndexed { i, c ->
                        val n = countAt(setOf(c), level)
                        CategoryCard(
                            index = i, title = shortCategory(c), subtitle = categorySubtitle(c).ifEmpty { c },
                            count = n, selected = c in selectedCats, enabled = n > 0,
                        ) {
                            selectedCats = if (c in selectedCats) selectedCats - c else selectedCats + c
                            selectedThemes = emptySet()
                        }
                    }
                    // Theme filter, when the selected categories have themes
                    val themes = (if (selectedCats.isEmpty()) emptyList() else selectedCats.flatMap { bank.themesOf(it) }).distinct().sorted()
                    if (themes.isNotEmpty()) {
                        Text("Thèmes (facultatif)", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (t in themes) FilterChip(
                                selected = t in selectedThemes,
                                onClick = { selectedThemes = if (t in selectedThemes) selectedThemes - t else selectedThemes + t },
                                label = { Text(t) },
                            )
                        }
                    }
                }

                // ---- Number of questions ----
                SectionCard("Nombre de questions") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (c in QuizEngine.COUNTS) FilterChip(
                            selected = count == c, onClick = { count = c },
                            label = { Text(if (c == 0) "Toutes" else "$c") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = KColors.Yellow, selectedLabelColor = KColors.Navy),
                        )
                    }
                    Text(
                        "$available question${if (available > 1) "s" else ""} disponible${if (available > 1) "s" else ""} pour cette sélection",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // ---- Timer ----
                SectionCard("Minuteur par question") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (s in listOf(0, 10, 20, 30)) FilterChip(
                            selected = timer == s, onClick = { timer = s },
                            label = { Text(if (s == 0) "Désactivé" else "$s s") },
                            leadingIcon = if (s > 0) ({ Icon(Icons.Filled.Timer, null, Modifier.size(18.dp)) }) else null,
                        )
                    }
                }

                // ---- Mode ----
                SectionCard("Mode") {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ModeCard(
                            "Entraînement", "Réponse et explication après chaque question", Icons.Filled.School,
                            modeName == Mode.TRAINING.name, Modifier.weight(1f)
                        ) { modeName = Mode.TRAINING.name }
                        ModeCard(
                            "Examen", "Corrigé complet seulement à la fin", Icons.Filled.CheckCircle,
                            modeName == Mode.EXAM.name, Modifier.weight(1f)
                        ) { modeName = Mode.EXAM.name }
                    }
                }
            }
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                val n = if (count == 0) available else minOf(count, available)
                PrimaryButton(
                    text = if (available == 0) "Aucune question disponible" else "Commencer · $n question${if (n > 1) "s" else ""}",
                    enabled = available > 0,
                    icon = Icons.Filled.PlayArrow,
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    onClick = {
                        if (count != 0 && count > available) confirmFewer = available
                        else nav.startGame(app, cfg())
                    },
                )
            }
        }
    }

    confirmFewer?.let { n ->
        AlertDialog(
            onDismissRequest = { confirmFewer = null },
            title = { Text("Moins de questions disponibles") },
            text = { Text("Ta sélection ne contient que $n question${if (n > 1) "s" else ""} au lieu de $count. Veux-tu continuer avec $n question${if (n > 1) "s" else ""} ?") },
            confirmButton = { TextButton(onClick = { confirmFewer = null; nav.startGame(app, cfg().copy(count = n)) }) { Text("Continuer") } },
            dismissButton = { TextButton(onClick = { confirmFewer = null }) { Text("Modifier") } },
        )
    }
}

@Composable
private fun LevelChip(label: String, selected: Boolean, enabled: Boolean, color: Color, locked: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, enabled = enabled, onClick = onClick,
        label = { Text(if (!enabled && !locked) "$label · Bientôt disponible" else label) },
        leadingIcon = if (locked) ({ Icon(Icons.Filled.Lock, null, Modifier.size(16.dp)) }) else null,
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = color, selectedLabelColor = Color.White),
    )
}

@Composable
private fun CategoryCard(index: Int, title: String, subtitle: String, count: Int, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val border = if (selected) BorderStroke(2.dp, KColors.Yellow) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp), border = border,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(if (index < 0) 5 else index, 42.dp)
            Spacer(Modifier.size(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                if (enabled) "$count" else "Bientôt\ndisponible", style = MaterialTheme.typography.labelMedium,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (selected) {
                Spacer(Modifier.size(8.dp)); Icon(Icons.Filled.CheckCircle, null, tint = KColors.Yellow)
            }
        }
    }
}

@Composable
private fun ModeCard(title: String, text: String, icon: ImageVector, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.clickable(onClick = onClick), shape = RoundedCornerShape(16.dp),
        border = if (selected) BorderStroke(2.dp, KColors.Yellow) else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
    ) {
        Column(Modifier.padding(12.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
