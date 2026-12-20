package com.chefvoice.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.chefvoice.app.model.MediaAttachment
import com.chefvoice.app.model.MediaType

// The pieces the redesigned screens share (0.11.22). Icons replaced emoji here: an emoji is drawn
// by the phone's maker, so the same button looked different on every phone and ignored the theme.

/**
 * The rounded search box. It keeps its own text ([TextFieldState]) instead of being handed a string
 * back on every letter: inside a list, that round trip could lose a letter of fast typing.
 */
@Composable
fun SearchBox(state: TextFieldState, hint: String, modifier: Modifier = Modifier) {
    val keyboard = LocalSoftwareKeyboardController.current
    OutlinedTextField(
        state = state,
        placeholder = { Text(hint) },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = if (state.text.isEmpty()) null else {
            { IconButton(onClick = { state.clearText() }) { Icon(Icons.Rounded.Close, contentDescription = "Clear search") } }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(28.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = { keyboard?.hide() },
        modifier = modifier.fillMaxWidth()
    )
}

/** An icon and its label, for the inside of a button, menu item or status line. */
@Composable
internal fun IconText(icon: ImageVector, text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, maxLines = maxLines, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
internal fun BackButton(onBack: () -> Unit) {
    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back") }
}

/**
 * Fades a screen in when [key] changes. Only the arriving screen is drawn: a cross-fade would keep
 * the leaving one composed, and leaving Create or Live has to release the microphone at once.
 */
@Composable
internal fun EnterFade(key: Any, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val shown = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { shown.animateTo(1f, tween(220)) }
    Box(
        modifier.graphicsLayer {
            alpha = shown.value
            translationY = (1f - shown.value) * 10.dp.toPx()
        }
    ) { content() }
}

/** A short fact about a recipe: how long, how many, how much. */
@Composable
internal fun FactChip(icon: ImageVector, text: String) {
    Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

/** One of a row of equal actions: an icon over a word. [description] is all TalkBack reads. */
@Composable
internal fun ActionTile(
    icon: ImageVector,
    label: String,
    description: String,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    state: String = "",
    onClick: () -> Unit
) {
    // The icon jumps as it turns on, so a tap is felt even when the word barely changes.
    val size by animateFloatAsState(
        if (selected) 1.15f else 1f,
        spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "actionTile"
    )
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier
    ) {
        Column(
            Modifier.fillMaxWidth()
                .clickable(role = Role.Button, onClick = onClick)
                .clearAndSetSemantics {
                    contentDescription = description
                    if (state.isNotBlank()) stateDescription = state
                }
                .heightIn(min = 68.dp)
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp).scale(size), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
    }
}

/** The recipe's own photos and videos, large, swiped through when there is more than one. */
@Composable
internal fun RecipeHero(media: List<MediaAttachment>, recipeTitle: String, onPlayVideo: (MediaAttachment) -> Unit) {
    if (media.isEmpty()) return
    var fullScreen by remember { mutableStateOf<MediaAttachment?>(null) }
    val pages = rememberPagerState { media.size }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pages,
            pageSpacing = 10.dp,
            modifier = Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(26.dp))
        ) { page ->
            val item = media.getOrNull(page) ?: return@HorizontalPager
            val video = item.type == MediaType.VIDEO
            val position = if (media.size > 1) ", ${page + 1} of ${media.size}" else ""
            Box(
                Modifier.fillMaxSize()
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (video) "Play video" else "See the whole photo"
                    ) { if (video) onPlayVideo(item) else fullScreen = item }
                    .semantics { contentDescription = "${if (video) "Video" else "Photo"} of $recipeTitle$position" },
                contentAlignment = Alignment.Center
            ) {
                MediaPicture(item, null, Modifier.fillMaxSize())
                if (video) {
                    Box(
                        Modifier.size(72.dp).background(Color.Black.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(44.dp)) }
                }
            }
        }
        if (media.size > 1) {
            Row(Modifier.padding(top = 10.dp).clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(media.size) { index ->
                    Box(
                        Modifier.size(width = if (index == pages.currentPage) 20.dp else 7.dp, height = 7.dp)
                            .background(
                                if (index == pages.currentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                CircleShape
                            )
                    )
                }
            }
        }
    }
    fullScreen?.let { item ->
        Dialog(onDismissRequest = { fullScreen = null }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                MediaPicture(item, "Photo of $recipeTitle", Modifier.fillMaxSize(), ContentScale.Fit)
                IconButton(
                    onClick = { fullScreen = null },
                    modifier = Modifier.align(Alignment.TopEnd).safeDrawingPadding().padding(8.dp)
                        .background(Color.Black.copy(alpha = 0.55f), CircleShape)
                ) { Icon(Icons.Rounded.Close, contentDescription = "Close photo", tint = Color.White) }
            }
        }
    }
}

/** A recipe picture, or a quiet icon while there is nothing to draw. */
@Composable
internal fun MediaPicture(
    attachment: MediaAttachment,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    ChefAsyncImage(mediaModel(attachment), contentDescription, modifier, contentScale) {
        Icon(
            if (attachment.type == MediaType.VIDEO) Icons.Rounded.Videocam else Icons.Rounded.Image,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(34.dp)
        )
    }
}

/** The microphone ChefVoice is named for: one big target that breathes while it is listening. */
@Composable
internal fun CaptureMicButton(listening: Boolean, enabled: Boolean, label: String, onClick: () -> Unit) {
    val pulse = if (listening) {
        val motion = rememberInfiniteTransition(label = "listening")
        val value by motion.animateFloat(1f, 1.14f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "listeningPulse")
        value
    } else 1f
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(148.dp), contentAlignment = Alignment.Center) {
            val color = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.4f)
            Box(Modifier.size(128.dp).scale(pulse).background(color.copy(alpha = color.alpha * 0.18f), CircleShape))
            Box(Modifier.size(100.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
                Icon(
                    if (listening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(50.dp)
                )
            }
        }
        Text(label, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}
