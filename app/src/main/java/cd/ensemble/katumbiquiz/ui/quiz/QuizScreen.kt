package cd.ensemble.katumbiquiz.ui.quiz

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.domain.PlayQuestion
import cd.ensemble.katumbiquiz.ui.Routes
import cd.ensemble.katumbiquiz.ui.components.PrimaryButton
import cd.ensemble.katumbiquiz.ui.components.ProgressBarLine
import cd.ensemble.katumbiquiz.ui.components.Tag
import cd.ensemble.katumbiquiz.ui.components.categoryColor
import cd.ensemble.katumbiquiz.ui.components.levelColor
import cd.ensemble.katumbiquiz.ui.theme.KColors
import cd.ensemble.katumbiquiz.ui.theme.LocalDark
import cd.ensemble.katumbiquiz.ui.theme.headerBrush

@Composable
fun QuizScreen(app: KatumbiApp, nav: NavHostController) {
    val vm: QuizViewModel = viewModel { QuizViewModel(app) }
    var askQuit by remember { mutableStateOf(false) }
    BackHandler { askQuit = true }

    LaunchedEffect(vm.finished) {
        if (vm.finished) nav.navigate(Routes.RESULTS) { popUpTo(Routes.HOME) }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // ---------- Header ----------
        Column(
            Modifier.fillMaxWidth().background(headerBrush()).statusBarsPadding().padding(start = 6.dp, end = 14.dp, bottom = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { askQuit = true }) { Icon(Icons.Filled.Close, "Quitter", tint = Color.White) }
                val total = vm.questions.size
                Text(
                    if (total == 0) "Chargement…" else "Question ${vm.index + 1}/$total",
                    style = MaterialTheme.typography.titleLarge, color = Color.White, modifier = Modifier.weight(1f)
                )
                if (vm.config.timerSeconds > 0 && total > 0) TimerRing(vm.secondsLeft, vm.config.timerSeconds)
            }
            if (vm.questions.isNotEmpty()) {
                ProgressBarLine((vm.index + if (vm.answered) 1 else 0) / vm.questions.size.toFloat(), Modifier.fillMaxWidth().padding(start = 10.dp))
                Spacer(Modifier.height(10.dp))
                vm.current?.let { q ->
                    val ci = app.bank.orderedCategories.indexOf(q.question.categorie)
                    Row(Modifier.padding(start = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Tag(shortCategory(q.question.categorie), categoryColor(ci))
                        Tag(q.question.niveau, levelColor(q.question.niveau))
                        q.question.theme?.takeIf { it.isNotBlank() }?.let { Tag(it, Color.White.copy(alpha = 0.22f)) }
                    }
                }
            }
        }

        if (vm.loading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }
        if (vm.questions.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("Aucune question ne correspond à cette sélection.", style = MaterialTheme.typography.bodyLarge)
            }
            return@Column
        }

        // ---------- Question ----------
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            AnimatedContent(
                targetState = vm.index,
                transitionSpec = {
                    (slideInHorizontally(tween(320)) { it } + fadeIn(tween(320))) togetherWith
                        (slideOutHorizontally(tween(260)) { -it / 2 } + fadeOut(tween(200)))
                },
                label = "question",
            ) { idx ->
                val q = vm.questions[idx]
                QuestionBody(q, if (idx == vm.index) vm.chosen else null, vm.isTraining, onAnswer = vm::answer)
            }
        }

        // ---------- Next button ----------
        AnimatedVisibility(vm.answered, enter = slideInVertically { it } + fadeIn()) {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                val last = vm.index + 1 >= vm.questions.size
                PrimaryButton(
                    if (last) "Voir les résultats" else "Suivante", onClick = vm::next,
                    icon = if (last) Icons.Filled.Flag else Icons.AutoMirrored.Filled.ArrowForward,
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp)
                )
            }
        }
    }

    if (askQuit) AlertDialog(
        onDismissRequest = { askQuit = false },
        title = { Text("Quitter la partie ?") },
        text = { Text("Ta progression dans cette partie sera perdue.") },
        confirmButton = { TextButton(onClick = { askQuit = false; nav.popBackStack(Routes.HOME, inclusive = false) }) { Text("Quitter") } },
        dismissButton = { TextButton(onClick = { askQuit = false }) { Text("Continuer") } },
    )
}

@Composable
private fun QuestionBody(q: PlayQuestion, chosen: Int?, training: Boolean, onAnswer: (Int) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 680.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 3.dp) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Box(Modifier.size(width = 54.dp, height = 6.dp).clip(RoundedCornerShape(50)).background(KColors.Yellow))
                    Spacer(Modifier.height(12.dp))
                    Text(q.question.question, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            q.answers.forEachIndexed { i, a ->
                var shown by remember(q) { mutableStateOf(false) }
                LaunchedEffect(q) { kotlinx.coroutines.delay(120L + i * 90L); shown = true }
                AnimatedVisibility(shown, enter = fadeIn(tween(250)) + slideInVertically(tween(300)) { it / 3 }) {
                    AnswerCard(
                        letter = "ABCD"[i.coerceAtMost(3)].toString(), text = a,
                        state = answerState(i, q.correctIndex, chosen, training),
                        enabled = chosen == null,
                    ) { onAnswer(i) }
                }
            }
            if (chosen != null && training) {
                AnimatedVisibility(true, enter = fadeIn(tween(350)) + slideInVertically(tween(350)) { it / 2 }) {
                    ExplanationBox(chosen == q.correctIndex, chosen < 0, q.question.explication)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

enum class AnswerState { NEUTRAL, SELECTED, CORRECT, WRONG, DIMMED }

fun answerState(i: Int, correct: Int, chosen: Int?, training: Boolean): AnswerState = when {
    chosen == null -> AnswerState.NEUTRAL
    !training -> if (i == chosen) AnswerState.SELECTED else AnswerState.DIMMED
    i == correct -> AnswerState.CORRECT
    i == chosen -> AnswerState.WRONG
    else -> AnswerState.DIMMED
}

@Composable
fun AnswerCard(letter: String, text: String, state: AnswerState, enabled: Boolean, onClick: () -> Unit) {
    val dark = LocalDark.current
    val bg by animateColorAsState(
        when (state) {
            AnswerState.CORRECT -> KColors.Green
            AnswerState.WRONG -> KColors.Red
            AnswerState.SELECTED -> KColors.DeepBlue
            else -> MaterialTheme.colorScheme.surface
        }, label = "bg"
    )
    val alpha by animateFloatAsState(if (state == AnswerState.DIMMED) 0.55f else 1f, label = "alpha")
    val onColored = state == AnswerState.CORRECT || state == AnswerState.WRONG || state == AnswerState.SELECTED
    val fg = if (onColored) Color.White else MaterialTheme.colorScheme.onSurface
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(20.dp), color = bg.copy(alpha = if (onColored) 1f else alpha),
        border = if (onColored) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = if (dark) 0.6f else 0.35f)),
        shadowElevation = if (state == AnswerState.NEUTRAL) 2.dp else 0.dp,
    ) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(CircleShape).background(
                    when (state) {
                        AnswerState.CORRECT, AnswerState.WRONG, AnswerState.SELECTED -> Color.White
                        else -> KColors.Yellow
                    }
                ),
                contentAlignment = Alignment.Center
            ) {
                when (state) {
                    AnswerState.CORRECT -> Icon(Icons.Filled.Check, "Bonne réponse", tint = KColors.Green)
                    AnswerState.WRONG -> Icon(Icons.Filled.Close, "Mauvaise réponse", tint = KColors.Red)
                    else -> Text(letter, style = MaterialTheme.typography.titleMedium, color = KColors.Navy, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.size(14.dp))
            Text(
                text, style = MaterialTheme.typography.bodyLarge, color = fg.copy(alpha = if (onColored) 1f else alpha),
                fontWeight = if (state == AnswerState.CORRECT) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ExplanationBox(correct: Boolean, timeout: Boolean, text: String) {
    Surface(shape = RoundedCornerShape(20.dp), color = KColors.Yellow, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                when { timeout -> "⏱ Temps écoulé"; correct -> "✅ Bonne réponse !"; else -> "❌ Ce n'est pas la bonne réponse" },
                style = MaterialTheme.typography.titleMedium, color = KColors.Navy, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Row {
                Text("💡", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.size(8.dp))
                Text(text, style = MaterialTheme.typography.bodyLarge, color = KColors.Navy)
            }
        }
    }
}

@Composable
private fun TimerRing(left: Int, total: Int) {
    val frac by animateFloatAsState(left / total.toFloat(), tween(900), label = "timer")
    val color = if (left <= 3) KColors.Red else KColors.Yellow
    Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(52.dp)) {
            val sw = 5.dp.toPx()
            drawCircle(Color.White.copy(alpha = 0.25f), style = Stroke(sw))
            drawArc(
                color, -90f, 360f * frac, false, topLeft = Offset(sw / 2, sw / 2),
                size = Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round)
            )
        }
        Text("$left", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
}
