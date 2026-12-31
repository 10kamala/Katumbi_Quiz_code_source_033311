package cd.ensemble.katumbiquiz.ui.revision

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import cd.ensemble.katumbiquiz.KatumbiApp
import cd.ensemble.katumbiquiz.data.FavoriteEntity
import cd.ensemble.katumbiquiz.data.Level
import cd.ensemble.katumbiquiz.data.Question
import cd.ensemble.katumbiquiz.data.shortCategory
import cd.ensemble.katumbiquiz.ui.components.EmptyNote
import cd.ensemble.katumbiquiz.ui.components.GradientScreen
import cd.ensemble.katumbiquiz.ui.components.Tag
import cd.ensemble.katumbiquiz.ui.components.categoryColor
import cd.ensemble.katumbiquiz.ui.components.levelColor
import cd.ensemble.katumbiquiz.ui.theme.KColors
import kotlinx.coroutines.launch
import java.text.Normalizer

private fun norm(s: String): String =
    Normalizer.normalize(s.lowercase(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

@Composable
fun RevisionScreen(app: KatumbiApp, nav: NavHostController) {
    val bank = app.bank
    val dao = remember { app.db.dao() }
    val scope = rememberCoroutineScope()
    val favs by dao.favoriteIds().collectAsState(initial = emptyList())
    val favSet = favs.toSet()

    var query by rememberSaveable { mutableStateOf("") }
    var cat by rememberSaveable { mutableStateOf<String?>(null) }
    var theme by rememberSaveable { mutableStateOf<String?>(null) }
    var level by rememberSaveable { mutableStateOf<String?>(null) }
    var onlyFav by rememberSaveable { mutableStateOf(false) }

    val searchIndex = remember(bank) { bank.questions.associate { it.id to norm(it.question + " " + it.reponses.joinToString(" ") + " " + it.explication) } }
    val q = norm(query.trim())
    val list = bank.questions.filter {
        (cat == null || it.categorie == cat) && (theme == null || it.theme == theme) &&
            (level == null || it.niveau == level) && (!onlyFav || it.id in favSet) &&
            (q.isEmpty() || q.split(" ").all { w -> searchIndex[it.id]!!.contains(w) })
    }
    val themes = cat?.let { bank.themesOf(it) } ?: emptyList()

    GradientScreen("Révision", onBack = { nav.popBackStack() }) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Rechercher un mot-clé…") }, singleLine = true, shape = RoundedCornerShape(16.dp),
                        leadingIcon = { Icon(Icons.Filled.Search, null) },
                        trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Filled.Clear, "Effacer") } },
                    )
                }
            }
            item {
                LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(onlyFav, { onlyFav = !onlyFav }, label = { Text("Favoris") }, leadingIcon = { Icon(Icons.Filled.Star, null, Modifier.size(18.dp)) }) }
                    items(Level.entries) { l -> FilterChip(level == l.label, { level = if (level == l.label) null else l.label }, label = { Text(l.label) }) }
                }
            }
            item {
                LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bank.orderedCategories) { c ->
                        FilterChip(cat == c, { cat = if (cat == c) null else c; theme = null }, label = { Text(shortCategory(c)) })
                    }
                }
            }
            if (themes.isNotEmpty()) item {
                LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themes) { t -> FilterChip(theme == t, { theme = if (theme == t) null else t }, label = { Text(t) }) }
                }
            }
            item {
                Text("${list.size} question(s)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp))
            }
            if (list.isEmpty()) item { Column(Modifier.padding(horizontal = 16.dp)) { EmptyNote(if (onlyFav && favSet.isEmpty()) "Aucun favori. Touche l'étoile d'une question pour l'ajouter." else "Aucune question ne correspond à ta recherche.") } }
            items(list, key = { it.id }) { item ->
                Column(Modifier.padding(horizontal = 16.dp)) {
                    RevisionCard(
                        item, bank.orderedCategories.indexOf(item.categorie), item.id in favSet,
                        onFav = {
                            scope.launch {
                                if (item.id in favSet) dao.removeFavorite(item.id) else dao.addFavorite(FavoriteEntity(item.id, System.currentTimeMillis()))
                            }
                        },
                    )
                }
            }
            item { Spacer(Modifier.size(24.dp)) }
        }
    }
}

@Composable
private fun RevisionCard(q: Question, catIndex: Int, fav: Boolean, onFav: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).clickable { open = !open }
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag(shortCategory(q.categorie), categoryColor(catIndex))
                    Tag(q.niveau, levelColor(q.niveau))
                }
                IconButton(onClick = onFav) {
                    Icon(if (fav) Icons.Filled.Star else Icons.Filled.StarBorder, if (fav) "Retirer des favoris" else "Ajouter aux favoris", tint = if (fav) KColors.Yellow else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text(q.question, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            if (!open) Text("Touche pour voir la réponse", style = MaterialTheme.typography.labelMedium, color = KColors.Sky)
            AnimatedVisibility(open) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    q.reponses.forEachIndexed { i, r ->
                        val good = i == q.bonneReponse
                        Text(
                            "${"ABCD"[i.coerceAtMost(3)]}. $r" + if (good) "  ✅" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (good) KColors.Green else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (good) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = KColors.Yellow) {
                        Text("💡 ${q.explication}", color = KColors.Navy, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}
