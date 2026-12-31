package cd.ensemble.katumbiquiz.ui.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.AppSettings
import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.domain.GameKind
import cd.ensemble.katumbiquiz.domain.Mode
import cd.ensemble.katumbiquiz.domain.QuizConfig
import cd.ensemble.katumbiquiz.domain.QuizEngine
import cd.ensemble.katumbiquiz.ui.Routes
import cd.ensemble.katumbiquiz.ui.components.Logo
import cd.ensemble.katumbiquiz.ui.components.PrimaryButton
import cd.ensemble.katumbiquiz.ui.components.ProgressBarLine
import cd.ensemble.katumbiquiz.ui.startGame
import cd.ensemble.katumbiquiz.ui.theme.KColors
import cd.ensemble.katumbiquiz.ui.theme.headerBrush
import cd.ensemble.katumbiquiz.util.today

@Composable
fun HomeScreen(app: KatumbiApp, nav: NavHostController) {
    val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = AppSettings())
    val seen by app.db.dao().seenFlow().collectAsStateWithLifecycle(initialValue = emptyList())
    val total = app.bank.questions.size
    val todayInt = today()
    val dailyDone = settings.dailyDoneDate == todayInt

    val logoScale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) { logoScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }

    Box(Modifier.fillMaxSize().background(headerBrush())) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.widthIn(max = 560.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(12.dp))
                Logo(150.dp, Modifier.scale(logoScale.value))
                Spacer(Modifier.height(14.dp))
                Text("Katumbi Quiz", style = MaterialTheme.typography.displaySmall, color = Color.White)
                Text(
                    "Le projet de société de Moïse Katumbi\navec Ensemble pour la République",
                    style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f), textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))

                // Progress in the question bank
                Column(Modifier.fillMaxWidth()) {
                    Row {
                        Text("Questions découvertes", style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.weight(1f))
                        Text("${seen.size} / $total", style = MaterialTheme.typography.labelMedium, color = KColors.Yellow)
                    }
                    Spacer(Modifier.height(6.dp))
                    ProgressBarLine(if (total == 0) 0f else seen.size / total.toFloat(), Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(22.dp))

                PrimaryButton("Jouer", onClick = { nav.navigate(Routes.SETUP) }, modifier = Modifier.fillMaxWidth(), icon = Icons.Filled.PlayArrow)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BigTile(
                        "Partie rapide", "10 questions au hasard", Icons.Filled.Bolt, Modifier.weight(1f)
                    ) {
                        nav.startGame(
                            app, QuizConfig(level = null, count = 10, mode = Mode.TRAINING, kind = GameKind.QUICK)
                        )
                    }
                    BigTile(
                        "Défi du jour",
                        if (dailyDone) "Fait : ${settings.dailyScore}/10" else "10 questions du jour",
                        if (dailyDone) Icons.Filled.CheckCircle else Icons.Filled.Today, Modifier.weight(1f)
                    ) {
                        val ids = QuizEngine.daily(app.bank.questions, app.bank.orderedCategories, todayInt).map { it.id }
                        nav.startGame(app, QuizConfig(level = null, count = ids.size, kind = GameKind.DAILY, fixedQuestionIds = ids))
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallTile("Révision", Icons.AutoMirrored.Filled.MenuBook, Modifier.weight(1f)) { nav.navigate(Routes.REVISION) }
                    SmallTile("Statistiques", Icons.Filled.BarChart, Modifier.weight(1f)) { nav.navigate(Routes.STATS) }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallTile("Réglages", Icons.Filled.Settings, Modifier.weight(1f)) { nav.navigate(Routes.SETTINGS) }
                    SmallTile("À propos", Icons.Filled.Info, Modifier.weight(1f)) { nav.navigate(Routes.ABOUT) }
                }
                Spacer(Modifier.height(18.dp))
                val lv = if (settings.unlockAll) "Tous les niveaux sont débloqués"
                else when (settings.unlocked) {
                    Level.FACILE -> "Niveau débloqué : Facile · 70 % en Facile pour débloquer Moyen"
                    Level.MOYEN -> "Niveaux débloqués : Facile, Moyen · 70 % en Moyen pour débloquer Difficile"
                    Level.DIFFICILE -> "Tous les niveaux sont débloqués"
                }
                Text(lv, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("#KatumbiQuiz", style = MaterialTheme.typography.titleMedium, color = KColors.Yellow, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun BigTile(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(118.dp).clickable(onClick = onClick), shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, null, tint = KColors.Yellow, modifier = Modifier.size(30.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
            }
        }
    }
}

@Composable
private fun SmallTile(title: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier.height(58.dp).clickable(onClick = onClick), shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.12f)
    ) {
        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = Color.White)
            Spacer(Modifier.size(10.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}
