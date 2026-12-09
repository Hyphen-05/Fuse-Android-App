package com.github.hyphen05.fuse.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.hyphen05.fuse.R

/**
 * The row at the foot of Settings that opens [MoreAppsPage]. Our other apps are only ever a plain menu entry like
 * this, never a card or prompt anywhere else, so the app doesn't count as showing ads.
 */
@Composable
fun MoreAppsRow(onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("More apps", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Cometfly, Ballpit and our website",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

/** Our other apps and the website, each a tile in its own icon's colours, the same in light and dark. */
@Composable
fun MoreAppsPage(onClose: () -> Unit) {
    val uri = LocalUriHandler.current
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars)) {
            Row(
                modifier = Modifier.padding(start = 4.dp, top = 8.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text("More apps", style = MaterialTheme.typography.titleLarge)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp)
                    .widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(TILE_GAP),
            ) {
                Text(
                    "More apps from us.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
                EqualHeights(gap = TILE_GAP) {
                    AppTile(COMETFLY) { uri.openUri(COMETFLY_URL) }
                    AppTile(BALLPIT) { uri.openUri(BALLPIT_URL) }
                }
                WebsiteTile { uri.openUri(COMETTEA_URL) }
            }
        }
    }
}

/** The tiles stacked with [gap] between, every one as tall as the tallest, so a store line that wraps doesn't leave them uneven. */
@Composable
private fun EqualHeights(gap: Dp, content: @Composable () -> Unit) {
    Layout(content = content) { children, constraints ->
        val width = constraints.maxWidth
        val height = children.maxOfOrNull { it.maxIntrinsicHeight(width) } ?: 0
        val placed = children.map { it.measure(Constraints.fixed(width, height)) }
        val spacing = gap.roundToPx()
        layout(width, placed.size * height + (placed.size - 1).coerceAtLeast(0) * spacing) {
            placed.forEachIndexed { index, tile -> tile.place(0, index * (height + spacing)) }
        }
    }
}

/** One app: its icon, name and store line, and a button in the icon's colours kept to the tile's foot. */
@Composable
private fun AppTile(app: OtherApp, onOpen: () -> Unit) {
    val colours = app.colours
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(TILE_CORNER),
        colors = CardDefaults.cardColors(containerColor = colours.tile, contentColor = colours.text),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxHeight().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                AppIcon(app.icon, ICON_SIZE, colours.iconEdge)
                Text(app.name, style = MaterialTheme.typography.headlineSmall)
            }
            Text(
                text = app.line,
                style = MaterialTheme.typography.bodyMedium,
                color = colours.textQuiet,
                modifier = Modifier.padding(top = 14.dp, bottom = 14.dp),
            )
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = onOpen,
                colors = ButtonDefaults.buttonColors(containerColor = colours.button, contentColor = colours.buttonText),
                modifier = Modifier.widthIn(min = BUTTON_MIN_WIDTH),
            ) {
                Text("Get it on Google Play")
            }
        }
    }
}

/** The website, in comettea.com's own colours, shaped like the tiles above it, its words and arrow in the middle. */
@Composable
private fun WebsiteTile(onOpen: () -> Unit) {
    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(TILE_CORNER),
        colors = CardDefaults.cardColors(containerColor = WEBSITE_TILE, contentColor = WEBSITE_TEXT),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
        ) {
            // No edge: the teacup's darker brown already stands off the tile.
            Image(
                painter = painterResource(R.drawable.more_apps_comettea),
                contentDescription = null,
                modifier = Modifier.size(WEBSITE_ICON_SIZE).clip(RoundedCornerShape(WEBSITE_ICON_SIZE * ICON_CORNER_SHARE)),
            )
            Column {
                Text("Visit our website", style = MaterialTheme.typography.titleMedium)
                Text("comettea.com", style = MaterialTheme.typography.bodyMedium, color = WEBSITE_ACCENT)
            }
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                tint = WEBSITE_ACCENT,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** An app's icon as a squircle, as Play shows them, with a faint [edge] since its background is the tile's colour. */
@Composable
private fun AppIcon(@DrawableRes icon: Int, size: Dp, edge: Color) {
    val shape = RoundedCornerShape(size * ICON_CORNER_SHARE)
    Image(
        painter = painterResource(icon),
        contentDescription = null,
        modifier = Modifier.size(size).clip(shape).border(1.dp, edge, shape),
    )
}

private class OtherApp(
    val name: String,
    val line: String,
    @param:DrawableRes val icon: Int,
    val colours: TileColours,
)

private class TileColours(
    val tile: Color,
    val text: Color,
    val textQuiet: Color,
    val button: Color,
    val buttonText: Color,
    val iconEdge: Color,
)

/** Cometfly's deep teal sky and its comet's pale glow. */
private val COMETFLY = OtherApp(
    name = "Cometfly",
    line = "MilkDrop, the Winamp visualizer, live to any music on your phone.",
    icon = R.drawable.more_apps_cometfly,
    colours = TileColours(
        tile = Color(0xFF083A52),
        text = Color(0xFFFFFFFF),
        textQuiet = Color(0xFFBFE3EA),
        button = Color(0xFFE9FAFC),
        buttonText = Color(0xFF083A52),
        iconEdge = Color(0xFF15566F),
    ),
)

/** Ballpit's cream paper and orange ball. */
private val BALLPIT = OtherApp(
    name = "Ballpit",
    line = "Drop, match, merge: grow a marble into a beach ball in a relaxing ball puzzle.",
    icon = R.drawable.more_apps_ballpit,
    colours = TileColours(
        tile = Color(0xFFFAF0E4),
        text = Color(0xFF1A1A1A),
        textQuiet = Color(0xFF4A3F33),
        button = Color(0xFFE8782A),
        buttonText = Color(0xFF1A1A1A),
        iconEdge = Color(0xFFE6D8C6),
    ),
)

private val WEBSITE_TILE = Color(0xFF2A201A)
private val WEBSITE_TEXT = Color(0xFFF1E6D6)
private val WEBSITE_ACCENT = Color(0xFFF2B35E)

private const val COMETFLY_URL = "https://play.google.com/store/apps/details?id=com.hyphen05.cometfly"
private const val BALLPIT_URL = "https://play.google.com/store/apps/details?id=com.hyphen05.ballpit"
private const val COMETTEA_URL = "https://comettea.com"

private val TILE_GAP = 12.dp
private val TILE_CORNER = 28.dp
private val ICON_SIZE = 64.dp
private val WEBSITE_ICON_SIZE = 48.dp

/** Wide enough for *Get it on Google Play*, so both buttons match. */
private val BUTTON_MIN_WIDTH = 188.dp

/** The squircle's corner as a share of the icon's side: 18 dp on 64. */
private const val ICON_CORNER_SHARE = 0.28f
