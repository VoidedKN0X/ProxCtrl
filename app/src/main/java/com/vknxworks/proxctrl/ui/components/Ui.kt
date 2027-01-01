package com.vknxworks.proxctrl.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.proxctrl.R
import com.vknxworks.proxctrl.container
import com.vknxworks.proxctrl.ui.nav.LocalNavigator
import com.vknxworks.proxctrl.ui.nav.YouRoute
import com.vknxworks.proxctrl.ui.theme.CtrlColors
import com.vknxworks.proxctrl.ui.theme.CtrlShapes
import com.vknxworks.proxctrl.ui.theme.CtrlType
import com.vknxworks.proxctrl.ui.theme.Gutter
import com.vknxworks.proxctrl.ui.theme.PulseColors
import com.vknxworks.proxctrl.ui.theme.pulseBackground
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

// ---------- Top bars ----------

/**
 * Top bar for pushed screens: a 44dp square back button and the title in the system font, on the
 * background (no Material fill). Handles the status bar inset itself.
 */
@Composable
fun ScreenTopBar(
    title: String,
    showBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val nav = LocalNavigator.current
    Row(
        Modifier
            .fillMaxWidth()
            .pulseBackground()
            .statusBarsPadding()
            .heightIn(min = 64.dp)
            .padding(start = Gutter, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBack) {
            CtrlSquareButton(Icons.AutoMirrored.Outlined.ArrowBack, stringResource(R.string.back), onClick = nav::back)
            Spacer(Modifier.width(14.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            // Two lines when large text needs them.
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        CompositionLocalProvider(LocalContentColor provides CtrlColors.Muted) { actions() }
    }
}

/**
 * Top of a main tab: the PROX/CTRL wordmark on the left, the profile picture on the right, and the
 * tab's headline below. [showTitle] = false leaves the headline to the screen (Overview's hero).
 */
@Composable
fun TabTitle(
    title: String,
    modifier: Modifier = Modifier,
    showProfile: Boolean = true,
    showTitle: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 60.dp).padding(start = Gutter, end = Gutter, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CtrlWordmark(stringResource(R.string.wordmark_name), Modifier.weight(1f))
            CompositionLocalProvider(LocalContentColor provides CtrlColors.Muted) { trailing() }
            if (showProfile) {
                Spacer(Modifier.width(6.dp))
                ProfileButton()
            }
        }
        if (showTitle) {
            Text(
                title,
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = CtrlColors.Text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = Gutter, end = Gutter, top = 0.dp, bottom = 10.dp),
            )
        }
    }
}

/** The keyboard is open on a phone on its side: there is room for a page's title or for the search field under it, not for both. */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun keyboardOnItsSide(): Boolean = WindowInsets.isImeVisible &&
    with(androidx.compose.ui.platform.LocalDensity.current) { androidx.compose.ui.platform.LocalWindowInfo.current.containerSize.height.toDp() < 480.dp }

/**
 * The profile picture: a 44dp rounded square with the server's initial and a small accent square
 * while connected. Tapping it opens the You page with the server, Settings and About (there is no
 * settings tab).
 */
@Composable
fun ProfileButton() {
    val nav = LocalNavigator.current
    val c = LocalContext.current.container
    val active by c.sessions.active.collectAsStateWithLifecycle()
    val access by c.sessions.access.collectAsStateWithLifecycle()
    val initial = active?.server?.initial
    val connected = active != null && !access.loading && access.error == null
    val label = stringResource(R.string.you_title)
    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(44.dp)
                .clip(CtrlShapes.Control)
                .background(CtrlColors.Surface)
                .border(1.dp, CtrlColors.ControlOutline, CtrlShapes.Control)
                .clickable(role = Role.Button, onClickLabel = label) { nav.navigate(YouRoute) }
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            if (initial.isNullOrBlank()) {
                Icon(Icons.Outlined.AccountCircle, null, Modifier.size(22.dp), tint = CtrlColors.Text)
            } else {
                Text(initial.take(1).uppercase(), style = MaterialTheme.typography.labelLarge, color = CtrlColors.Text)
            }
        }
        if (connected) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-1).dp, y = (-1).dp)
                    .size(12.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CtrlColors.Background)
                    .padding(2.dp)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(CtrlColors.Accent),
            )
        }
    }
}

// ---------- Grouped lists (settings, account, detail pages) ----------

/** A surface card of related rows with 1dp dividers, under an optional mono section label. */
@Composable
fun Group(
    title: String? = null,
    modifier: Modifier = Modifier,
    footer: String? = null,
    content: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth().padding(horizontal = Gutter, vertical = 8.dp)) {
        if (title != null) {
            CtrlSectionLabel(title, Modifier.padding(start = 16.dp, bottom = 8.dp))
        }
        CtrlCard(contentPadding = PaddingValues(0.dp)) {
            // Each row is its own child, so dividers go between rows (and never around hidden ones).
            DividedColumn(Modifier.fillMaxWidth(), content = content)
        }
        if (footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                modifier = Modifier.padding(start = 16.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

/** The corner radius of [CtrlShapes.Card], for the rows of a card that is drawn one row at a time. */
private val GroupCorner = 22.dp
private val GroupTopShape = RoundedCornerShape(topStart = GroupCorner, topEnd = GroupCorner)
private val GroupBottomShape = RoundedCornerShape(bottomStart = GroupCorner, bottomEnd = GroupCorner)

/**
 * One row of a [Group] for lazy lists. Every row is its own list item, so only the rows on screen
 * are composed, and together they look like one grouped card: the [first] row carries the section
 * [title], the top padding and the rounded top, the [last] row the rounded bottom, the [footer] and
 * the bottom padding, and every row but the first has the 1dp divider on top. The outline is the
 * card's own: a rounded rectangle drawn past the row's edges where the card goes on.
 */
@Composable
fun GroupSlice(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    title: String? = null,
    footer: String? = null,
    content: @Composable () -> Unit,
) {
    val outline = CtrlColors.Outline
    val shape = when {
        first && last -> CtrlShapes.Card
        first -> GroupTopShape
        last -> GroupBottomShape
        else -> RectangleShape
    }
    Column(
        modifier.fillMaxWidth().padding(
            start = Gutter,
            end = Gutter,
            top = if (first) 8.dp else 0.dp,
            bottom = if (last) 8.dp else 0.dp,
        ),
    ) {
        if (first && title != null) {
            CtrlSectionLabel(title, Modifier.padding(start = 4.dp, bottom = 8.dp))
        }
        Surface(
            shape = shape,
            color = CtrlColors.Surface,
            contentColor = CtrlColors.Text,
            modifier = Modifier.fillMaxWidth().drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                if (!first) drawRect(outline, Offset.Zero, Size(size.width, stroke))
                val radius = GroupCorner.toPx()
                val beyond = radius + stroke
                val top = if (first) stroke / 2 else -beyond
                val bottom = if (last) size.height - stroke / 2 else size.height + beyond
                clipRect {
                    drawRoundRect(
                        color = outline,
                        topLeft = Offset(stroke / 2, top),
                        size = Size(size.width - stroke, bottom - top),
                        cornerRadius = CornerRadius(radius - stroke / 2),
                        style = Stroke(stroke),
                    )
                }
            },
        ) {
            content()
        }
        if (last && footer != null) {
            Text(
                footer,
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp),
            )
        }
    }
}

@Composable
private fun RowIcon(icon: ImageVector, tint: Color) {
    Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(PulseColors.Tile), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(18.dp), tint = if (tint == CtrlColors.Muted) CtrlColors.Text else tint)
    }
    Spacer(Modifier.width(14.dp))
}

@Composable
private fun RowTexts(title: String, subtitle: String?, titleColor: Color, modifier: Modifier, subtitleLines: Int = 3) {
    Column(modifier) {
        // A soft hyphen in a title only counts with hyphenation on; without it a long word breaks at any letter.
        val hyphens = if ('\u00AD' in title) Hyphens.Auto else Hyphens.None
        Text(title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, hyphens = hyphens), color = titleColor, maxLines = 6, overflow = TextOverflow.Ellipsis)
        if (!subtitle.isNullOrBlank()) {
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = CtrlColors.Muted,
                maxLines = subtitleLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GroupRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = CtrlColors.Muted,
    titleColor: Color = CtrlColors.Text,
    showChevron: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) RowIcon(icon, iconTint)
        // A row that only shows information says all of it; one you tap keeps to six lines.
        RowTexts(title, subtitle, titleColor, Modifier.weight(1f), subtitleLines = if (onClick == null) Int.MAX_VALUE else 10)
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        } else if (showChevron) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, Modifier.size(20.dp), tint = CtrlColors.Muted)
        }
    }
}

/** A row with a Signal switch. The whole row is one switch for TalkBack. */
@Composable
fun GroupSwitch(title: String, subtitle: String? = null, checked: Boolean, icon: ImageVector? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 62.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onValueChange = onChange,
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) RowIcon(icon, CtrlColors.Muted)
        // What a switch does is only said here, so all of it shows, also with large text.
        RowTexts(title, subtitle, CtrlColors.Text, Modifier.weight(1f), subtitleLines = Int.MAX_VALUE)
        Spacer(Modifier.width(12.dp))
        CtrlSwitch(checked, onCheckedChange = null)
    }
}

/** A row showing the current value; tapping opens a sheet to pick another. */
@Composable
fun <T> GroupChoice(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    icon: ImageVector? = null,
    onPick: (T) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val current = options.firstOrNull { it.first == selected }?.second.orEmpty()
    GroupRow(title, current, icon, showChevron = true, onClick = { open = true })
    if (open) {
        ChoiceSheet(title, options, selected, onDismiss = { open = false }) { onPick(it); open = false }
    }
}

@Composable
fun <T> ChoiceSheet(
    title: String,
    options: List<Pair<T, String>>,
    selected: T?,
    onDismiss: () -> Unit,
    onPick: (T) -> Unit,
) {
    if (LocalAppCovered.current) return
    ModalBottomSheet(modifier = panelTop(), onDismissRequest = onDismiss, containerColor = CtrlColors.Surface, shape = CtrlSheetShape) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
        LazyColumn(Modifier.navigationBarsPadding(), contentPadding = PaddingValues(bottom = 16.dp)) {
            items(options, key = { it.second }) { (value, label) ->
                val isSel = value == selected
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(value) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSel) CtrlColors.AccentText else CtrlColors.Text,
                        modifier = Modifier.weight(1f),
                    )
                    if (isSel) Icon(Icons.Outlined.Check, stringResource(R.string.selected), tint = CtrlColors.AccentText)
                }
            }
        }
    }
}

// ---------- Buttons ----------

/** The one main action on a screen: accent fill, 56dp tall. */
@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    CtrlButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 56.dp),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text,
            Modifier.weight(1f, fill = false),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize),
            textAlign = TextAlign.Center,
            maxLines = roomFor(1),
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---------- Empty states ----------

/** Centred icon, title and explanation for a screen with nothing to show yet. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    // Scrolls when large text or a short window doesn't fit it all; inside a parent that already scrolls (unbounded
    // height) it has no scrolling of its own: nested scrolling crashes.
    androidx.compose.foundation.layout.BoxWithConstraints(modifier.fillMaxSize()) {
    val minHeight = maxHeight
    val scroll = if (constraints.hasBoundedHeight) {
        Modifier.verticalScroll(androidx.compose.foundation.rememberScrollState()).heightIn(min = minHeight)
    } else {
        Modifier
    }
    Column(
        Modifier.fillMaxWidth().then(scroll).padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(72.dp).clip(RoundedCornerShape(24.dp)).background(CtrlColors.Surface).border(1.dp, CtrlColors.Outline, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(30.dp), tint = CtrlColors.AccentText) }
        Spacer(Modifier.height(18.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = CtrlColors.Muted,
            textAlign = TextAlign.Center,
        )
        if (action != null) {
            Spacer(Modifier.height(20.dp))
            action()
        }
    }
    }
}

/** How many lines a text may take: with large text three times as many, so that what fitted in [n] lines still does. */
@Composable
fun roomFor(n: Int): Int = if (LocalDensity.current.fontScale > 1.3f) n * 3 else n

/**
 * A title with a value at its right. With large text a value that doesn't fit beside the whole title goes under it, so
 * the title isn't cut or broken in the middle of a word.
 */
@Composable
fun TitleAndValue(title: @Composable (Modifier) -> Unit, alignment: Alignment.Vertical = Alignment.CenterVertically, value: @Composable () -> Unit) {
    if (LocalDensity.current.fontScale <= 1.3f) {
        Row(verticalAlignment = alignment) {
            title(Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            value()
        }
    } else {
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = alignment) {
            title(Modifier.padding(end = 8.dp))
            value()
        }
    }
}

/** Messages at the bottom of a page: the newest shows at once, one still there or still waiting makes room for it. */
class Messages(private val host: SnackbarHostState, private val scope: CoroutineScope) {
    private var saying: Job? = null

    /** Doesn't wait until the message is gone, so nothing after it is held up. */
    fun say(message: String) {
        saying?.cancel()
        saying = scope.launch { host.showSnackbar(message) }
    }
}

@Composable
fun rememberMessages(host: SnackbarHostState): Messages {
    val scope = rememberCoroutineScope()
    return remember(host) { Messages(host, scope) }
}

/**
 * The room above a panel. Without it, a panel pads its own top by how near it is to the edge, which changes its height,
 * which moves it again: one that is almost as tall as the screen never came to rest, and didn't react to taps any more.
 */
@Composable
fun panelTop(): Modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top))
