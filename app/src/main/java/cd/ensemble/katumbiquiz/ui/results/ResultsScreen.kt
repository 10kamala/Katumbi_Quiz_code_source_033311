package cd.ensemble.katumbiquiz.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.AnswerResult
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.domain.GameKind
import cd.ensemble.katumbiquiz.domain.QuizEngine
import cd.ensemble.katumbiquiz.ui.Routes
import cd.ensemble.katumbiquiz.ui.components.Logo
import cd.ensemble.katumbiquiz.ui.components.PrimaryButton
import cd.ensemble.katumbiquiz.ui.components.SecondaryButton
import cd.ensemble.katumbiquiz.ui.startGame
import cd.ensemble.katumbiquiz.ui.theme.KColors
import cd.ensemble.katumbiquiz.ui.theme.headerBrush
import cd.ensemble.katumbiquiz.util.ShareScore
import cd.ensemble.katumbiquiz.util.formatDuration
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun ResultsScreen(app: KatumbiApp, nav: NavHostController) {
    val result = app.lastResult
    val context = LocalContext.current
    BackHandler { nav.popBackStack(Routes.HOME, inclusive = false) }
    if (result == null) {
        LaunchedEffect(Unit) { nav.popBackStack(Routes.HOME, inclusive = false) }
        return
    }
    val pct = QuizEngine.percent(result.correct, result.total)
    val wrongIds = result.answers.filter { !it.correct }.map { it.play.question.id }
    val cfg = result.config
    val levelLabel = cfg.level?.label ?: "Tous niveaux"
    val catLabel = when (cfg.kind) {
        GameKind.DAILY -> "Défi du jour"
        GameKind.QUICK -> "Partie rapide"
        GameKind.ERRORS -> "Mes erreurs"
        else -> if (cfg.categories.isEmpty()) "Toutes les catégories" else "${cfg.categories.size} catégorie(s)"
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        LazyColumn(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            item {
                Column(
                    Modifier.fillMaxWidth().background(headerBrush(), RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
                        .statusBarsPadding().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Logo(56.dp)
                    Spacer(Modifier.height(12.dp))
                    ScoreRing(pct)
                    Spacer(Modifier.height(10.dp))
                    Text("${result.correct} / ${result.total} bonnes réponses", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("Temps : ${formatDuration(result.durationMs)} · $levelLabel · $catLabel", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Text(QuizEngine.message(pct), style = MaterialTheme.typography.titleMedium, color = KColors.Yellow, textAlign = TextAlign.Center)
                }
            }
            item {
                Column(Modifier.widthIn(max = 680.dp).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    result.newlyUnlocked?.let {
                        Surface(shape = RoundedCornerShape(18.dp), color = KColors.Green) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LockOpen, null, tint = Color.White)
                                Spacer(Modifier.size(10.dp))
                                Text(it, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                    PrimaryButton("Rejouer", onClick = {
                        nav.startGame(app, if (cfg.fixedQuestionIds != null && cfg.kind != GameKind.DAILY) cfg else cfg.copy())
                    }, icon = Icons.Filled.Replay, modifier = Modifier.fillMaxWidth())
                    if (wrongIds.isNotEmpty()) SecondaryButton("Rejouer mes erreurs (${wrongIds.size})", onClick = {
                        nav.startGame(app, cfg.copy(kind = GameKind.ERRORS, fixedQuestionIds = wrongIds, count = wrongIds.size))
                    }, icon = Icons.Filled.Refresh, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton("Nouvelle partie", onClick = {
                            nav.navigate(Routes.SETUP) { popUpTo(Routes.HOME) }
                        }, icon = Icons.Filled.Tune, modifier = Modifier.weight(1f))
                        SecondaryButton("Partager", onClick = {
                            ShareScore.share(context, result.correct, result.total, pct, levelLabel, catLabel)
                        }, icon = Icons.Filled.Share, modifier = Modifier.weight(1f))
                    }
                    SecondaryButton("Accueil", onClick = { nav.popBackStack(Routes.HOME, inclusive = false) }, icon = Icons.Filled.Home, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Text("Correction détaillée", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
                }
            }
            itemsIndexed(result.answers) { i, a -> Box(Modifier.widthIn(max = 680.dp).padding(horizontal = 16.dp, vertical = 5.dp)) { CorrectionItem(i + 1, a) } }
            item { Spacer(Modifier.navigationBarsPadding().height(24.dp)) }
        }
        if (pct >= 80) Confetti()
    }
}

@Composable
private fun ScoreRing(pct: Int) {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(pct) { anim.animateTo(pct / 100f, tween(1200, easing = FastOutSlowInEasing)) }
    val color = when { pct >= 80 -> KColors.Green; pct >= 50 -> KColors.Yellow; else -> KColors.Red }
    Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(150.dp)) {
            val sw = 14.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.2f), style = Stroke(sw))
            drawArc(color, -90f, 360f * anim.value, false, Offset(sw / 2, sw / 2), Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round))
        }
        Text("${(anim.value * 100).toInt()} %", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun CorrectionItem(n: Int, a: AnswerResult) {
    var open by remember { mutableStateOf(!a.correct) }
    val q = a.play
    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(if (a.correct) KColors.Green else KColors.Red), contentAlignment = Alignment.Center) {
                    Icon(if (a.correct) Icons.Filled.Check else Icons.Filled.Close, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.size(10.dp))
                Text("$n. ${q.question.question}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface)
                Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (open) {
                if (!a.correct) Text(
                    if (a.chosen == null) "Ta réponse : temps écoulé" else "Ta réponse : ${q.answers[a.chosen]}",
                    color = KColors.Red, style = MaterialTheme.typography.bodyMedium
                )
                Text("Bonne réponse : ${q.answers[q.correctIndex]}", color = KColors.Green, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Surface(shape = RoundedCornerShape(14.dp), color = KColors.Yellow.copy(alpha = 0.9f)) {
                    Text("💡 ${q.question.explication}", color = KColors.Navy, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                }
            }
        }
    }
}

/** Simple falling confetti, drawn on a Canvas (no extra library). */
@Composable
private fun Confetti() {
    val t = remember { Animatable(0f) }
    LaunchedEffect(Unit) { t.animateTo(1f, tween(3500, easing = LinearEasing)) }
    val pieces = remember {
        val r = Random(7)
        val colors = listOf(KColors.Yellow, KColors.Sky, KColors.Green, KColors.Red, Color.White)
        List(90) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.4f, 0.6f + r.nextFloat() * 0.8f, r.nextFloat() * 6.28f, colors.indices.random(r).toFloat()) }
    }
    val colors = listOf(KColors.Yellow, KColors.Sky, KColors.Green, KColors.Red, Color.White)
    if (t.value >= 1f) return
    Canvas(Modifier.fillMaxSize()) {
        pieces.forEach { p ->
            val y = (-0.1f - p[1] + t.value * p[2] * 1.6f) * size.height
            val x = (p[0] + 0.05f * sin(p[3] + t.value * 12f)) * size.width
            val w = 9.dp.toPx(); val h = 14.dp.toPx() * (0.5f + 0.5f * cos(p[3] + t.value * 15f))
            drawRect(colors[p[4].toInt()].copy(alpha = 1f - t.value * 0.6f), Offset(x, y), Size(w, h))
        }
    }
}
