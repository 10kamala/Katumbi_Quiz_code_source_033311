package cd.ensemble.katumbiquiz.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cd.ensemble.katumbiquiz.R
import cd.ensemble.katumbiquiz.ui.theme.KColors
import cd.ensemble.katumbiquiz.ui.theme.headerBrush

/** Screen with the blue gradient header (back button + title) and a content area limited in width on tablets. */
@Composable
fun GradientScreen(
    title: String,
    onBack: (() -> Unit)?,
    actions: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Box(
            Modifier.fillMaxWidth().background(headerBrush()).statusBarsPadding()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour", tint = Color.White)
                    }
                } else Spacer(Modifier.width(12.dp))
                Text(
                    title, style = MaterialTheme.typography.titleLarge, color = Color.White,
                    modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                actions()
            }
        }
        Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.navigationBars), contentAlignment = Alignment.TopCenter) {
            Box(Modifier.widthIn(max = 720.dp).fillMaxSize()) { content() }
        }
    }
}

@Composable
fun Logo(size: Dp, modifier: Modifier = Modifier) {
    Image(
        painterResource(R.drawable.logo), contentDescription = "Logo MK Ensemble",
        modifier = modifier.size(size).clip(CircleShape)
    )
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: ImageVector? = null) {
    Button(
        onClick = onClick, enabled = enabled, modifier = modifier.height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = KColors.Yellow, contentColor = KColors.Navy),
        contentPadding = PaddingValues(horizontal = 20.dp)
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(10.dp)) }
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    OutlinedButton(
        onClick = onClick, modifier = modifier.height(52.dp), shape = RoundedCornerShape(16.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        if (icon != null) { Icon(icon, null); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

/** Small rounded label ("Facile", "Pilier 2"...). */
@Composable
fun Tag(text: String, color: Color, modifier: Modifier = Modifier, textColor: Color = Color.White) {
    Surface(shape = RoundedCornerShape(50), color = color, modifier = modifier) {
        Text(
            text, style = MaterialTheme.typography.labelSmall, color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp), maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

fun levelColor(label: String): Color = when (label) {
    "Facile" -> KColors.Green
    "Moyen" -> Color(0xFFF29E1F)
    "Difficile" -> KColors.Red
    else -> KColors.DeepBlue
}

/** Icon and colour for a category, by its position in the file (pillars 1 to 4, then overview). */
fun categoryIcon(index: Int): ImageVector = when (index) {
    0 -> Icons.Filled.AccountBalance
    1 -> Icons.Filled.Factory
    2 -> Icons.Filled.Groups
    3 -> Icons.Filled.Eco
    4 -> Icons.Filled.TravelExplore
    else -> Icons.Filled.Apps
}

fun categoryColor(index: Int): Color = KColors.Pillars[index.mod(KColors.Pillars.size)]

@Composable
fun CategoryBadge(index: Int, size: Dp = 44.dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(categoryColor(index)),
        contentAlignment = Alignment.Center
    ) { Icon(categoryIcon(index), null, tint = Color.White, modifier = Modifier.size(size * 0.55f)) }
}

/** Card section with a title, used on several screens. */
@Composable
fun SectionCard(title: String?, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface, shadowElevation = 2.dp, tonalElevation = 1.dp
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (title != null) Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            content()
        }
    }
}

@Composable
fun ProgressBarLine(progress: Float, modifier: Modifier = Modifier, color: Color = KColors.Yellow, track: Color = Color.White.copy(alpha = 0.3f)) {
    Box(modifier.height(8.dp).clip(RoundedCornerShape(50)).background(track)) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(50)).background(color))
    }
}

@Composable
fun EmptyNote(text: String) {
    Box(
        Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)).padding(18.dp)
    ) { Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}
