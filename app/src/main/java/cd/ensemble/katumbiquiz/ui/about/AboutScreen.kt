package cd.ensemble.katumbiquiz.ui.about

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.categorySubtitle
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.ui.components.CategoryBadge
import cd.ensemble.katumbiquiz.ui.components.GradientScreen
import cd.ensemble.katumbiquiz.ui.components.Logo
import cd.ensemble.katumbiquiz.ui.components.SectionCard

@Composable
fun AboutScreen(nav: NavHostController) {
    val context = LocalContext.current
    val app = context.applicationContext as KatumbiApp
    val version = runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull() ?: "1.0.0"

    GradientScreen("À propos", onBack = { nav.popBackStack() }) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Logo(110.dp)
            Text("Katumbi Quiz", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Version $version", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SectionCard("Pourquoi ce quiz ?") {
                Text(
                    "Katumbi Quiz est une application de sensibilisation. Elle permet à chacun de découvrir, de manière ludique, " +
                        "le projet de société de Moïse Katumbi porté par Ensemble pour la République : ses quatre piliers, ses propositions " +
                        "et les explications qui les accompagnent.\n\nJoue seul ou défie tes amis, révise à ton rythme et partage ton score " +
                        "pour inviter d'autres personnes à connaître le projet. Les questions et les explications sont fournies par l'équipe " +
                        "de l'application et reprennent le contenu du projet de société.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            SectionCard("Les catégories du quiz") {
                app.bank.orderedCategories.forEachIndexed { i, c ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        CategoryBadge(i, 38.dp)
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(shortCategory(c), style = MaterialTheme.typography.titleSmall)
                            val sub = categorySubtitle(c)
                            if (sub.isNotEmpty()) Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${app.bank.questions.count { it.categorie == c }}", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            SectionCard("Fonctionnement") {
                Text(
                    "• ${app.bank.questions.size} questions, 3 niveaux (Facile, Moyen, Difficile).\n" +
                        "• Parties de 5, 10, 15, 20, 30, 50, 100 questions ou toutes.\n" +
                        "• Mode Entraînement (correction immédiate) ou Examen (correction à la fin).\n" +
                        "• L'application fonctionne entièrement hors connexion ; tes données restent sur ton téléphone.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text("#KatumbiQuiz", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.size(16.dp))
        }
    }
}
