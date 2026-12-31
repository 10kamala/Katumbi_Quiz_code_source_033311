package cd.ensemble.katumbiquiz.ui.settings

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.widget.Toast
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.AppSettings
import cd.ensemble.katumbiquiz.data.ThemeMode
import cd.ensemble.katumbiquiz.ui.components.GradientScreen
import cd.ensemble.katumbiquiz.ui.components.SecondaryButton
import cd.ensemble.katumbiquiz.ui.components.SectionCard
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(app: KatumbiApp, nav: NavHostController) {
    val s by app.settings.settings.collectAsState(initial = AppSettings())
    val repo = app.settings
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var confirmReset by remember { mutableStateOf(false) }
    var scale by remember(s.textScale) { mutableFloatStateOf(s.textScale) }

    GradientScreen("Réglages", onBack = { nav.popBackStack() }) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionCard("Thème") {
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { i, m ->
                        SegmentedButton(
                            selected = s.theme == m, onClick = { scope.launch { repo.setTheme(m) } },
                            shape = SegmentedButtonDefaults.itemShape(i, ThemeMode.entries.size)
                        ) { Text(m.label) }
                    }
                }
            }
            SectionCard("Taille du texte") {
                Text("Exemple de question : quel est le premier pilier ?", style = MaterialTheme.typography.bodyLarge)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("A", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = scale, onValueChange = { scale = it }, valueRange = 0.85f..1.4f, steps = 10,
                        onValueChangeFinished = { scope.launch { repo.setTextScale(scale) } }, modifier = Modifier.weight(1f).padding(horizontal = 10.dp)
                    )
                    Text("A", style = MaterialTheme.typography.headlineSmall)
                }
            }
            SectionCard("Sons et vibrations") {
                SwitchRow("Effets sonores", s.sounds) { scope.launch { repo.setSounds(it) } }
                SwitchRow("Vibrations", s.vibration) { scope.launch { repo.setVibration(it) } }
            }
            SectionCard("Niveaux") {
                SwitchRow("Débloquer tous les niveaux", s.unlockAll) { scope.launch { repo.setUnlockAll(it) } }
                Text(
                    "Sinon, obtiens au moins 70 % sur une partie d'au moins 5 questions du niveau le plus élevé débloqué pour accéder au suivant.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            SectionCard("Données") {
                SecondaryButton("Réinitialiser les statistiques", onClick = { confirmReset = true }, icon = Icons.Filled.DeleteForever, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.size(12.dp))
        }
    }

    if (confirmReset) AlertDialog(
        onDismissRequest = { confirmReset = false },
        icon = { Icon(Icons.Filled.DeleteForever, null) },
        title = { Text("Tout réinitialiser ?") },
        text = { Text("L'historique des parties, les questions vues, le défi du jour et les niveaux débloqués seront effacés. Les favoris sont conservés. Cette action est définitive.") },
        confirmButton = {
            TextButton(onClick = {
                confirmReset = false
                scope.launch {
                    app.db.dao().clearGames(); app.db.dao().clearSeen(); repo.resetProgress()
                    Toast.makeText(context, "Statistiques réinitialisées", Toast.LENGTH_SHORT).show()
                }
            }) { Text("Réinitialiser") }
        },
        dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Annuler") } },
    )
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
