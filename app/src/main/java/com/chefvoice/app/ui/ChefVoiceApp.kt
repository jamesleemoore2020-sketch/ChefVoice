package com.chefvoice.app.ui

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.util.Log
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
import android.os.Build
import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.chefvoice.app.R
import androidx.core.content.FileProvider
import com.chefvoice.app.analytics.ChefAnalytics
import com.chefvoice.app.media.AudioPlayer
import com.chefvoice.app.media.AudioRecorder
import com.chefvoice.app.media.RecipeSpeaker
import com.chefvoice.app.media.copyPickedMedia
import com.chefvoice.app.model.Ingredient
import com.chefvoice.app.model.ChefNotification
import com.chefvoice.app.model.ChefProfile
import com.chefvoice.app.model.ChefReport
import com.chefvoice.app.model.ChefSearchResult
import com.chefvoice.app.model.DirectConversation
import com.chefvoice.app.model.DirectMessage
import com.chefvoice.app.model.LiveComment
import com.chefvoice.app.model.LiveSession
import com.chefvoice.app.model.MediaAttachment
import com.chefvoice.app.model.MediaType
import com.chefvoice.app.model.NotificationPreferences
import com.chefvoice.app.model.RecipeCollection
import com.chefvoice.app.model.SecondPassLimits
import com.chefvoice.app.model.ShoppingItem
import com.chefvoice.app.model.FoundingAccess
import com.chefvoice.app.model.FreeTierLimits
import com.chefvoice.app.model.ProEntitlement
import com.chefvoice.app.model.ProTierLimits
import com.chefvoice.app.model.Recipe
import com.chefvoice.app.model.RecipeComment
import com.chefvoice.app.model.stepIdAt
import com.chefvoice.app.notifications.ChefVoiceForegroundService
import com.chefvoice.app.model.TranscriptSegment
import com.chefvoice.app.model.VoiceClip
import com.chefvoice.app.util.shareRecipe
import com.chefvoice.app.util.shareText
import com.chefvoice.app.util.parseTagsInput
import com.chefvoice.app.util.tagMatchesQuery
import com.chefvoice.app.voice.CookingSessionCapture
import com.chefvoice.app.util.CookCommand
import com.chefvoice.app.importer.RecipeUrl
import com.chefvoice.app.util.MeasurementSystem
import com.chefvoice.app.util.RecipeSearch
import com.chefvoice.app.util.RecipeView
import com.chefvoice.app.util.CookCommands
import com.chefvoice.app.util.StepIngredients
import com.chefvoice.app.util.StepTimer
import com.chefvoice.app.util.StepTimers
import com.chefvoice.app.voice.CookCommandListener
import com.chefvoice.app.voice.CookingSessionParser
import com.chefvoice.app.voice.IngredientParser
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class Tab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector = icon) {
    LIBRARY("Recipes", Icons.AutoMirrored.Outlined.MenuBook, Icons.AutoMirrored.Rounded.MenuBook),
    CREATE("Create", Icons.Outlined.Mic, Icons.Rounded.Mic),
    COMMUNITY("Community", Icons.Outlined.Groups, Icons.Rounded.Groups),
    MESSAGES("Messages", Icons.Rounded.Mail),
    NOTIFICATIONS("Notifications", Icons.Rounded.Notifications),
    LIVE("Live", Icons.Outlined.Sensors, Icons.Rounded.Sensors),
    PROFILE("Profile", Icons.Outlined.Person, Icons.Rounded.Person)
}

private val AndroidPrimaryTabs = listOf(Tab.LIBRARY, Tab.CREATE, Tab.COMMUNITY, Tab.LIVE, Tab.PROFILE)

private enum class SpeechTarget { INGREDIENT, STEP }

// Both schemes name every role Material 3 components read. They used to set ten, and the
// rest fell back to Material's baseline purples: lavender-grey cards, nav bar and selected-tab
// pill in light, purple-grey ones in Blackout. The added roles are the neutral and container
// tones Material's own tonal-spot algorithm derives from the brand orange #F06423; Blackout's
// containers sit a few tones darker, to stay near-black.
//
// primary is #B03E0E, not the brand #F06423 (audit F20). White on #F06423 is 3.2:1, below
// the 4.5:1 a button label needs. The audit's #C94A12 fixes white labels (4.7:1), but
// Material also draws every TextButton label in primary, on tinted cards and dialogs, where
// #C94A12 is 3.6-3.8:1. #B03E0E is at least 4.58:1 on every surface here and 5.9:1 under
// white. The brand orange stays in the artwork.
private val ChefVoiceColorScheme = lightColorScheme(
    primary = Color(0xFFB03E0E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBCE),
    onPrimaryContainer = Color(0xFF71361D),
    inversePrimary = Color(0xFFFFB599),
    secondary = Color(0xFFD93A22),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBCE),
    onSecondaryContainer = Color(0xFF5D4035),
    tertiary = Color(0xFF685E30),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF1E3A8),
    onTertiaryContainer = Color(0xFF4F471A),
    background = Color(0xFFFFFBF8),
    onBackground = Color(0xFF241A16),
    surface = Color(0xFFFFFBF8),
    onSurface = Color(0xFF241A16),
    surfaceVariant = Color(0xFFFFEEE6),
    onSurfaceVariant = Color(0xFF665049),
    surfaceTint = Color(0xFFB03E0E),
    inverseSurface = Color(0xFF392E2A),
    inverseOnSurface = Color(0xFFFFEDE7),
    outline = Color(0xFF85736D),
    outlineVariant = Color(0xFFD8C2BB),
    surfaceBright = Color(0xFFFFFBF8),
    surfaceDim = Color(0xFFE8D6D1),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF1EC),
    surfaceContainer = Color(0xFFFCEAE4),
    surfaceContainerHigh = Color(0xFFF6E4DF),
    surfaceContainerHighest = Color(0xFFF1DFD9)
)

private val ChefVoiceBlackoutColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A50),
    onPrimary = Color(0xFF1C0D06),
    primaryContainer = Color(0xFF71361D),
    onPrimaryContainer = Color(0xFFFFDBCE),
    inversePrimary = Color(0xFFB03E0E),
    secondary = Color(0xFFFF7665),
    onSecondary = Color(0xFF240704),
    secondaryContainer = Color(0xFF5D4035),
    onSecondaryContainer = Color(0xFFFFDBCE),
    tertiary = Color(0xFFD4C78E),
    onTertiary = Color(0xFF383006),
    tertiaryContainer = Color(0xFF4F471A),
    onTertiaryContainer = Color(0xFFF1E3A8),
    background = Color(0xFF050505),
    onBackground = Color(0xFFF7F1ED),
    surface = Color(0xFF0D0D0D),
    onSurface = Color(0xFFF7F1ED),
    surfaceVariant = Color(0xFF1A1411),
    onSurfaceVariant = Color(0xFFD0C1BA),
    surfaceTint = Color(0xFFFF8A50),
    inverseSurface = Color(0xFFF1DFD9),
    inverseOnSurface = Color(0xFF392E2A),
    outline = Color(0xFFA08D86),
    outlineVariant = Color(0xFF40322D),
    surfaceBright = Color(0xFF322824),
    surfaceDim = Color(0xFF050505),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF140C09),
    surfaceContainer = Color(0xFF1A110E),
    surfaceContainerHigh = Color(0xFF231A16),
    surfaceContainerHighest = Color(0xFF2B221E)
)

/** What the chef picked in Profile. SYSTEM follows the phone's dark theme (audit F26). */
internal enum class Appearance(val label: String) {
    SYSTEM("Auto"),
    LIGHT("Light"),
    BLACKOUT("Blackout")
}

private const val APPEARANCE_PREF = "appearance"

/**
 * Before 0.11.19 the only setting was a "blackout" flag, written when the chef pressed the
 * switch. A stored flag is therefore a choice they made and is kept; a chef who never
 * touched it follows the phone.
 */
private fun loadAppearance(prefs: android.content.SharedPreferences): Appearance =
    when (prefs.getString(APPEARANCE_PREF, null)) {
        "system" -> Appearance.SYSTEM
        "light" -> Appearance.LIGHT
        "blackout" -> Appearance.BLACKOUT
        else -> when {
            !prefs.contains("blackout") -> Appearance.SYSTEM
            prefs.getBoolean("blackout", false) -> Appearance.BLACKOUT
            else -> Appearance.LIGHT
        }
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChefVoiceApp(
    pendingLiveSessionId: String = "",
    onLiveNotificationConsumed: (String) -> Unit = {},
    pendingNotificationEventId: String = "",
    onNotificationEventConsumed: (String) -> Unit = {},
    // Text another app shared into ChefVoice, which should hold a link to a recipe page.
    pendingSharedText: String = "",
    onSharedTextConsumed: () -> Unit = {},
    // True while the screen is dark (Blackout, or the black brand cover), so MainActivity can
    // match the system bar icons and window background to the app rather than to the phone.
    onDarkThemeChange: (Boolean) -> Unit = {},
    // Tests hand in a factory so they can keep the state and feed it (an unread alert, a
    // shopping line). MainActivity never passes one.
    createAppState: (android.content.Context) -> ChefAppState = ::ChefAppState
) {
    val context = LocalContext.current
    val appState = remember { createAppState(context.applicationContext) }
    val appearancePrefs = remember { context.applicationContext.getSharedPreferences("chefvoice_appearance", 0) }
    var appearance by remember { mutableStateOf(loadAppearance(appearancePrefs)) }
    val systemDark = isSystemInDarkTheme()
    val blackoutMode = when (appearance) {
        Appearance.SYSTEM -> systemDark
        Appearance.LIGHT -> false
        Appearance.BLACKOUT -> true
    }
    var tab by remember { mutableStateOf(Tab.LIBRARY) }
    val tabHistory = remember { mutableStateListOf<Tab>() }
    var showBrandCover by remember { mutableStateOf(true) }
    var showHostExitDialog by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    // Keeps each tab's scroll position while a recipe is open on top of it, so Back returns to
    // the same card instead of the top of the list.
    val tabStates = rememberSaveableStateHolder()

    fun navigateTab(next: Tab, rememberCurrent: Boolean = true) {
        if (next == tab) return
        if (rememberCurrent && tabHistory.lastOrNull() != tab) tabHistory.add(tab)
        tab = next
    }

    val selectedLive = appState.selectedLiveSession
    val hostingActiveLive = selectedLive?.hostId == appState.signedInUserId && selectedLive?.status == "LIVE"

    fun requestAppBack() {
        when {
            appState.showShoppingList -> appState.showShoppingList = false
            appState.showRecipeImport -> appState.closeRecipeImport()
            appState.cookingRecipe != null -> appState.cookingRecipe = null
            appState.selectedConversation != null -> appState.closeConversation()
            appState.selectedRecipe != null -> appState.closeRecipe()
            appState.selectedChefUid.isNotBlank() -> appState.closeChefProfile()
            appState.selectedLiveSession != null && hostingActiveLive -> showHostExitDialog = true
            appState.selectedLiveSession != null -> appState.closeLiveSession()
            appState.showMealPlan -> appState.showMealPlan = false
            tabHistory.isNotEmpty() -> tab = tabHistory.removeAt(tabHistory.lastIndex)
        }
    }

    BackHandler(
        enabled = appState.showShoppingList || appState.showRecipeImport || appState.cookingRecipe != null || appState.selectedConversation != null || appState.selectedRecipe != null ||
            appState.selectedChefUid.isNotBlank() || appState.selectedLiveSession != null || appState.showMealPlan || tabHistory.isNotEmpty()
    ) { requestAppBack() }

    val liveSafetyScope = rememberCoroutineScope()
    DisposableEffect(lifecycleOwner, hostingActiveLive, selectedLive?.id) {
        // A brief ON_STOP/ON_START round trip also happens when Android shows the
        // camera/mic runtime-permission prompt while already LIVE (it launches a
        // separate system activity), so ending the live immediately on ON_STOP was
        // killing every fresh broadcast the instant it started. Give it a short grace
        // window and only actually end the live if the app is still stopped after it.
        var pendingEndJob: Job? = null
        val observer = LifecycleEventObserver { _, event ->
            Log.d("ChefVoiceLive", "lifecycle event=$event hostingActiveLive=$hostingActiveLive selectedLiveId=${selectedLive?.id} status=${selectedLive?.status}")
            when (event) {
                Lifecycle.Event.ON_STOP -> if (hostingActiveLive) {
                    Log.d("ChefVoiceLive", "ON_STOP while hosting -- scheduling safety-end in 4s")
                    pendingEndJob = liveSafetyScope.launch {
                        delay(4000)
                        Log.d("ChefVoiceLive", "grace window elapsed -- calling endLiveForSafety")
                        appState.endLiveForSafety("Live ended because ChefVoice left the foreground. Camera and microphone are off.")
                    }
                }
                Lifecycle.Event.ON_START -> {
                    if (pendingEndJob != null) Log.d("ChefVoiceLive", "ON_START -- cancelling pending safety-end")
                    pendingEndJob?.cancel()
                    pendingEndJob = null
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            pendingEndJob?.cancel()
        }
    }

    DisposableEffect(appState) {
        onDispose { appState.close() }
    }

    DisposableEffect(lifecycleOwner, appState) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) appState.refreshEmailVerification()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        delay(800)
        showBrandCover = false
    }

    val screenDark = blackoutMode || showBrandCover
    LaunchedEffect(screenDark) { onDarkThemeChange(screenDark) }

    LaunchedEffect(pendingLiveSessionId, appState.liveSessionsReady) {
        if (pendingLiveSessionId.isBlank()) return@LaunchedEffect
        navigateTab(Tab.LIVE, rememberCurrent = false)
        if (!appState.liveSessionsReady) return@LaunchedEffect
        appState.liveSessions.firstOrNull { it.id == pendingLiveSessionId }?.let(appState::openLiveSession)
        onLiveNotificationConsumed(pendingLiveSessionId)
    }

    LaunchedEffect(pendingNotificationEventId, appState.notificationsReady, appState.notifications.size) {
        if (pendingNotificationEventId.isBlank() || !appState.notificationsReady) return@LaunchedEffect
        val notification = appState.notifications.firstOrNull { it.id == pendingNotificationEventId }
        if (notification != null) appState.openNotification(notification)
        onNotificationEventConsumed(pendingNotificationEventId)
    }

    // Opening the import screen takes Create, the cook-along or a Live off the screen, and with it
    // an unsaved recipe, a running timer or the broadcast. A shared link waits for those instead.
    val busyWith = when {
        appState.selectedLiveSession != null -> "the Live"
        appState.cookingRecipe != null -> "cooking"
        tab == Tab.CREATE -> "the recipe you are creating"
        else -> ""
    }
    var sharedLinkNoticeClosed by remember(pendingSharedText) { mutableStateOf(false) }
    LaunchedEffect(pendingSharedText, busyWith) {
        if (pendingSharedText.isBlank() || busyWith.isNotBlank()) return@LaunchedEffect
        appState.openRecipeImport(pendingSharedText)
        onSharedTextConsumed()
    }

    MaterialTheme(colorScheme = if (blackoutMode) ChefVoiceBlackoutColorScheme else ChefVoiceColorScheme) {
        Surface(Modifier.fillMaxSize()) {
            if (showBrandCover) {
                // The brand cover is deliberately full-bleed behind the system bars.
                BrandCoverScreen()
            } else Box(
                // Everything else keeps clear of the status bar, navigation bar and
                // display cutout. Screens that bypass Scaffold used to draw underneath
                // them, because targetSdk 36 makes edge-to-edge mandatory.
                Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
            ) { when {
                appState.showShoppingList -> ShoppingListScreen(
                    items = appState.shoppingItems,
                    message = appState.shoppingMessage,
                    onBack = { appState.showShoppingList = false },
                    onToggle = appState::setShoppingItemChecked,
                    onRemove = appState::removeShoppingItem,
                    onClearChecked = appState::clearCheckedShoppingItems,
                    onClearAll = appState::clearShoppingList,
                    onShare = { shareText(context, "ChefVoice shopping list", appState.shoppingShareText()) },
                    onDismissMessage = appState::dismissShoppingMessage
                )
                appState.showRecipeImport -> RecipeImportScreen(
                    initialAddress = appState.recipeImportAddress,
                    busy = appState.recipeImportBusy,
                    message = appState.recipeImportMessage,
                    onImport = appState::importRecipeFromUrl,
                    onBack = appState::closeRecipeImport
                )
                appState.cookingRecipe != null -> CookingScreen(
                    recipe = appState.cookingRecipe!!,
                    view = appState.recipeViewFor(appState.cookingRecipe!!),
                    onBack = { appState.cookingRecipe = null },
                    playingVoice = appState.playingVoice,
                    onPlayVoice = appState::playVoice,
                    onStopVoice = appState::stopVoice
                )
                appState.selectedConversation != null -> ConversationScreen(
                    conversation = appState.selectedConversation!!,
                    messages = appState.directMessages,
                    currentUserId = appState.signedInUserId,
                    otherUserBlocked = appState.isUserBlocked(appState.selectedConversation!!.otherUserId(appState.signedInUserId)),
                    messageBusy = appState.messageBusy,
                    loading = appState.directMessagesLoading,
                    errorMessage = appState.directMessagesError,
                    blockStatusError = appState.blockStatusError,
                    cloudMessage = appState.cloudMessage,
                    onBack = appState::closeConversation,
                    onSetBlocked = appState::setConversationUserBlocked,
                    onReportMessage = appState::reportDirectMessage,
                    onSend = appState::sendDirectMessage
                )
                appState.selectedRecipe != null -> {
                    val recipe = appState.selectedRecipe!!
                    RecipeDetailScreen(
                        recipe = recipe,
                        isOwned = appState.isOwned(recipe),
                        isLiked = appState.isLiked(recipe.id),
                        isBookmarked = appState.isBookmarked(recipe.id),
                        isFollowing = appState.isFollowing(recipe.authorId),
                        canFollow = recipe.authorId.isNotBlank() && recipe.authorId != appState.signedInUserId,
                        canMessage = appState.isSignedIn && recipe.authorId.isNotBlank() && recipe.authorId != appState.signedInUserId,
                        authorProfile = appState.recipeAuthorProfile,
                        comments = appState.comments,
                        focusedCommentId = appState.focusedCommentId,
                        isSignedIn = appState.isSignedIn,
                        signedInUserId = appState.signedInUserId,
                        cloudMessage = appState.cloudMessage,
                        secondPassAvailable = appState.hasSecondPassAudio(recipe),
                        secondPassBusy = appState.secondPassBusyRecipeId == recipe.id,
                        secondPassMessage = appState.secondPassMessage,
                        recipeMutationBusy = appState.recipeMutationBusyId == recipe.id,
                        onBack = appState::closeRecipe,
                        onShare = { shareRecipe(context, recipe) },
                        onPublish = { appState.publish(recipe) },
                        onUnpublish = { appState.unpublish(recipe) },
                        onDelete = { appState.deleteRecipe(recipe) },
                        onAddMedia = { attachment -> appState.addRecipeMedia(recipe.id, attachment) },
                        onRemoveMedia = { mediaId -> appState.removeRecipeMedia(recipe.id, mediaId) },
                        onRemoveIngredient = { ingredientId -> appState.removeRecipeIngredient(recipe.id, ingredientId) },
                        onRemoveStep = { stepId -> appState.removeRecipeStep(recipe.id, stepId) },
                        onUpdateTimes = { prep, cook -> appState.updateRecipeTimes(recipe.id, prep, cook) },
                        onUpdateTags = { tags -> appState.updateRecipeTags(recipe.id, tags) },
                        onCook = { appState.cookingRecipe = recipe },
                        playingVoice = appState.playingVoice,
                        onPlayVoice = appState::playVoice,
                        onStopVoice = appState::stopVoice,
                        onLike = { appState.toggleLike(recipe) },
                        onBookmark = { appState.toggleBookmark(recipe) },
                        onFollow = { appState.toggleFollow(recipe) },
                        onAuthorProfile = { appState.openChefProfile(recipe.authorId) },
                        onMessage = { appState.startConversationWith(recipe) },
                        onReportRecipe = { appState.reportRecipe(recipe) },
                        onReportComment = appState::reportRecipeComment,
                        onComment = appState::addComment,
                        onReply = appState::addRecipeReply,
                        onRunSecondPass = { appState.runSecondPass(recipe) },
                        onAcceptSecondPass = { issueId -> appState.acceptSecondPassIssue(recipe.id, issueId) },
                        onKeepSecondPass = { issueId -> appState.keepCurrentForSecondPassIssue(recipe.id, issueId) },
                        onAcceptSecondPassMethod = { issueId -> appState.acceptSecondPassMethodIssue(recipe.id, issueId) },
                        onKeepSecondPassMethod = { issueId -> appState.keepCurrentForSecondPassMethodIssue(recipe.id, issueId) },
                        collections = appState.collections,
                        collectionIdsForRecipe = appState.collectionsContaining(recipe.id).map { it.id }.toSet(),
                        onSetInCollection = { collectionId, inCollection ->
                            appState.setRecipeInCollection(collectionId, recipe.id, inCollection)
                        },
                        onCreateCollection = appState::createCollection,
                        view = appState.recipeViewFor(recipe),
                        onViewChange = { appState.recipeView = it },
                        onAddToShoppingList = { factor -> appState.addRecipeToShoppingList(recipe, factor) },
                        onOpenShoppingList = { appState.showShoppingList = true },
                        shoppingMessage = appState.shoppingMessage,
                        onDismissShoppingMessage = appState::dismissShoppingMessage,
                        importNotice = if (appState.importNoticeRecipeId == recipe.id) appState.importNotice else "",
                        onDismissImportNotice = appState::dismissImportNotice,
                        gathered = appState.gatheredIngredients(recipe.id),
                        onGathered = { id, done -> appState.setIngredientGathered(recipe.id, id, done) },
                        onClearGathered = { appState.clearGathered(recipe.id) },
                        canPlan = appState.isOwned(recipe) || appState.isBookmarked(recipe.id),
                        onPlan = { day, meal -> appState.planRecipe(recipe, day, meal) }
                    )
                }
                appState.selectedChefUid.isNotBlank() -> PublicChefProfileScreen(
                    uid = appState.selectedChefUid,
                    profile = appState.selectedChefProfile,
                    followerCount = appState.selectedChefFollowerCount,
                    recipes = appState.publicRecipesFor(appState.selectedChefUid),
                    isFollowing = appState.isFollowing(appState.selectedChefUid),
                    isSelf = appState.selectedChefUid == appState.signedInUserId,
                    isSignedIn = appState.isSignedIn,
                    loading = appState.selectedChefProfileLoading,
                    activeLive = appState.activeLiveFor(appState.selectedChefUid),
                    isBlocked = appState.isUserBlocked(appState.selectedChefUid),
                    onBack = appState::closeChefProfile,
                    onFollow = { appState.toggleFollowUid(appState.selectedChefUid) },
                    onMessage = { appState.startConversationWithChef(appState.selectedChefUid, appState.selectedChefProfile?.displayName ?: "Chef") },
                    onReport = { appState.reportChef(appState.selectedChefUid) },
                    onToggleBlock = { appState.setUserBlocked(appState.selectedChefUid, !appState.isUserBlocked(appState.selectedChefUid)) },
                    onWatchLive = { live ->
                        appState.closeChefProfile()
                        if (appState.selectedRecipe != null) appState.closeRecipe()
                        appState.openLiveSession(live)
                    },
                    onOpenRecipe = appState::openRecipeFromChefProfile
                )
                appState.selectedLiveSession != null -> LiveRoomScreen(
                    session = appState.selectedLiveSession!!,
                    comments = appState.liveComments,
                    isSignedIn = appState.isSignedIn,
                    isHost = appState.selectedLiveSession!!.hostId == appState.signedInUserId,
                    signedInUserId = appState.signedInUserId,
                    hostProfile = appState.liveHostProfile,
                    isFollowing = appState.isFollowing(appState.selectedLiveSession!!.hostId),
                    canFollow = appState.isSignedIn && appState.selectedLiveSession!!.hostId != appState.signedInUserId,
                    liveBusy = appState.liveBusy,
                    cloudMessage = appState.cloudMessage,
                    onBack = { if (hostingActiveLive) showHostExitDialog = true else appState.closeLiveSession() },
                    onEnd = appState::endLive,
                    onHostReady = { appState.markLiveReady(appState.selectedLiveSession!!.id) },
                    onFollow = { appState.toggleFollowUid(appState.selectedLiveSession!!.hostId) },
                    onOpenHostProfile = { if (!hostingActiveLive) appState.openChefProfile(appState.selectedLiveSession!!.hostId) },
                    onComment = appState::addLiveComment,
                    onReact = appState::reactLive
                )
                appState.showMealPlan -> MealPlanScreen(
                    entries = appState.mealPlan,
                    recipes = (appState.recipes + appState.bookmarkedRecipes()).distinctBy { it.id },
                    recipeFor = appState::plannedRecipe,
                    message = appState.mealPlanMessage,
                    onDismissMessage = { appState.mealPlanMessage = "" },
                    onBack = { appState.showMealPlan = false },
                    onPlan = appState::planRecipe,
                    onRemove = appState::removePlanned,
                    onOpen = appState::openRecipe,
                    onShop = appState::shopForWeek,
                    onOpenShoppingList = { appState.showShoppingList = true }
                )
                else -> Scaffold(
                    // The root Box above already applies safeDrawing, so Scaffold
                    // must not add the same padding a second time.
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        // The keyboard needs the room more than the tabs do: left in place, the
                        // bar sat on top of it and covered what was being typed or found.
                        if (!WindowInsets.isImeVisible) ChefVoiceNavigationBar(
                            // Messages and Notifications are opened from Community's banner or
                            // from Profile, never from the bar, so on either of them no tab was
                            // highlighted. The tab they were opened from stays highlighted now.
                            selected = if (tab in AndroidPrimaryTabs) tab
                                else tabHistory.lastOrNull { it in AndroidPrimaryTabs } ?: Tab.COMMUNITY,
                            communityUnread = appState.unreadConversationCount + appState.unreadNotificationCount,
                            onSelect = { navigateTab(it) }
                        )
                    }
                ) { padding ->
                    EnterFade(tab, Modifier.padding(padding)) { tabStates.SaveableStateProvider(tab.name) {
                        when (tab) {
                            Tab.LIBRARY -> LibraryScreen(
                                recipes = appState.recipesInCollection(appState.activeCollectionId),
                                cookbook = appState.bookmarkedRecipes(),
                                isSignedIn = appState.isSignedIn,
                                collections = appState.collections,
                                activeCollectionId = appState.activeCollectionId,
                                onSelectCollection = { appState.activeCollectionId = it },
                                onDeleteCollection = appState::deleteCollection,
                                shoppingUncheckedCount = appState.shoppingUncheckedCount,
                                onShoppingList = { appState.showShoppingList = true },
                                onImport = { appState.openRecipeImport() },
                                onMealPlan = { appState.mealPlanMessage = ""; appState.showMealPlan = true },
                                onOpen = appState::openRecipe,
                                onCreate = { navigateTab(Tab.CREATE) },
                                onCommunity = { navigateTab(Tab.COMMUNITY) },
                                restoreOfferCount = if (appState.restoreOffered) appState.restorableRecipes.size else 0,
                                restoreRunning = appState.restoreRunning,
                                restoreStatus = appState.restoreStatus,
                                onRestore = appState::restoreRecipes,
                                onDismissRestore = appState::dismissRestoreOffer
                            )
                            Tab.CREATE -> CreateRecipeScreen(
                                authorName = appState.displayName,
                                onSaved = {
                                    appState.saveRecipe(it)
                                    // Recorded here rather than inside saveRecipe, which
                                    // is also the update path for edits, second-pass
                                    // accepts and publishing. Only this callback means a
                                    // chef finished making a new recipe.
                                    ChefAnalytics.recipeCompleted()
                                    navigateTab(Tab.LIBRARY)
                                }
                            )
                            Tab.COMMUNITY -> CommunityScreen(
                                communityItems = appState.communityItems(),
                                cloudConfigured = appState.cloudConfigured,
                                isSignedIn = appState.isSignedIn,
                                signedInUserId = appState.signedInUserId,
                                cloudMessage = appState.cloudMessage,
                                chefSearchResults = appState.chefSearchResults,
                                chefSearchBusy = appState.chefSearchBusy,
                                chefSearchError = appState.chefSearchError,
                                communityHasMore = appState.communityHasMore,
                                communityLoadingMore = appState.communityLoadingMore,
                                onLoadMore = appState::loadMoreCommunity,
                                isFollowing = appState::isFollowing,
                                onFollowChef = appState::toggleFollowUid,
                                onSearchChefs = appState::searchChefs,
                                isLiked = appState::isLiked,
                                isBookmarked = appState::isBookmarked,
                                isUserBlocked = appState::isUserBlocked,
                                onLike = appState::toggleLike,
                                onBookmark = appState::toggleBookmark,
                                onOpen = appState::openRecipe,
                                onChefProfile = appState::openChefProfile,
                                onMessageChef = appState::startConversationWithChef,
                                onReportRecipe = appState::reportRecipe,
                                onToggleBlock = { uid -> appState.setUserBlocked(uid, !appState.isUserBlocked(uid)) },
                                unreadMessageCount = appState.unreadConversationCount,
                                unreadNotificationCount = appState.unreadNotificationCount,
                                onMessages = { navigateTab(Tab.MESSAGES) },
                                onNotifications = { navigateTab(Tab.NOTIFICATIONS) }
                            )
                            Tab.MESSAGES -> MessagesScreen(
                                conversations = appState.conversations,
                                currentUserId = appState.signedInUserId,
                                isSignedIn = appState.isSignedIn,
                                loading = appState.messageInboxLoading,
                                errorMessage = appState.messageInboxError,
                                readStatusError = appState.messageReadError,
                                unreadCount = appState.unreadConversationCount,
                                isUnread = appState::isConversationUnread,
                                isBlocked = { conversation -> appState.isUserBlocked(conversation.otherUserId(appState.signedInUserId)) },
                                cloudMessage = appState.cloudMessage,
                                onOpen = appState::openConversation,
                                onCommunity = { navigateTab(Tab.COMMUNITY) },
                                onProfile = { navigateTab(Tab.PROFILE) }
                            )
                            Tab.NOTIFICATIONS -> NotificationsScreen(
                                notifications = appState.notifications,
                                isSignedIn = appState.isSignedIn,
                                loading = appState.isSignedIn && !appState.notificationsReady,
                                errorMessage = appState.notificationsError,
                                unreadCount = appState.unreadNotificationCount,
                                preferences = appState.notificationPreferences,
                                preferencesReady = appState.notificationPreferencesReady,
                                preferencesError = appState.notificationPreferencesError,
                                onPreferencesChange = appState::updateNotificationPreferences,
                                onOpen = appState::openNotification,
                                onDismiss = appState::dismissNotification,
                                onMarkAllRead = appState::markAllNotificationsRead,
                                onClearRead = appState::clearReadNotifications
                            )
                            Tab.LIVE -> LiveHubScreen(
                                sessions = appState.liveSessions,
                                cloudConfigured = appState.cloudConfigured,
                                isSignedIn = appState.isSignedIn,
                                liveBusy = appState.liveBusy,
                                cloudMessage = appState.cloudMessage,
                                signedInUserId = appState.signedInUserId,
                                isFollowing = appState::isFollowing,
                                profileForUid = appState::chefProfile,
                                onStartLive = appState::startLive,
                                onOpenLive = appState::openLiveSession,
                                onChefProfile = appState::openChefProfile,
                                onProfile = { navigateTab(Tab.PROFILE) }
                            )
                            Tab.PROFILE -> ProfileScreen(
                                cloudConfigured = appState.cloudConfigured,
                                isSignedIn = appState.isSignedIn,
                                signedInEmail = appState.signedInEmail,
                                signedInEmailVerified = appState.signedInEmailVerified,
                                moderatorAccess = appState.moderatorAccess,
                                moderationReports = appState.moderationReports,
                                moderationError = appState.moderationError,
                                displayName = appState.displayName,
                                bio = appState.profileBio,
                                photoUrl = appState.profilePhotoUrl,
                                coverPhotoUrl = appState.profileCoverPhotoUrl,
                                favoriteThings = appState.profileFavoriteThings,
                                recipeCount = appState.recipes.size,
                                publicCount = appState.recipes.count { it.isPublic },
                                followerCount = appState.ownFollowerCount,
                                followingCount = appState.followingCount,
                                bookmarkCount = appState.bookmarkCount,
                                bookmarks = appState.bookmarkedRecipes(),
                                accountBusy = appState.accountBusy,
                                cloudMessage = appState.cloudMessage,
                                needsReauthForDelete = appState.needsReauthForDelete,
                                isPro = appState.isPro,
                                proEntitlement = appState.proEntitlement,
                                proPreviewAvailable = appState.proPreviewAvailable,
                                proPreviewOverride = appState.proPreviewOverride,
                                onProPreviewChange = { appState.proPreviewOverride = it },
                                onSeePro = { appState.showPaywall(PaywallTrigger.PROFILE) },
                                secondPassUsed = appState.secondPassUsedThisMonth,
                                secondPassLimit = appState.secondPassMonthlyLimit,
                                cloudRecipeCount = appState.cloudRecipeCount,
                                unreadMessageCount = appState.unreadConversationCount,
                                unreadNotificationCount = appState.unreadNotificationCount,
                                appearance = appearance,
                                darkTheme = blackoutMode,
                                onAppearanceChange = { choice ->
                                    appearance = choice
                                    appearancePrefs.edit().putString(APPEARANCE_PREF, choice.name.lowercase(Locale.ROOT)).apply()
                                },
                                onSaveProfile = appState::saveProfile,
                                onUploadProfilePhoto = appState::uploadProfilePhoto,
                                onMessages = { navigateTab(Tab.MESSAGES) },
                                onNotifications = { navigateTab(Tab.NOTIFICATIONS) },
                                onCommunity = { navigateTab(Tab.COMMUNITY) },
                                onSignIn = appState::signIn,
                                onSignUp = appState::signUp,
                                onResetPassword = appState::sendPasswordReset,
                                onVerifyEmail = appState::sendVerificationEmail,
                                onDeleteAccount = appState::deleteChefVoiceAccount,
                                onConfirmDeletePassword = appState::confirmAccountDeletionWithPassword,
                                onCancelDeleteReauth = appState::cancelAccountDeletionReauth,
                                onModerateReport = appState::moderateReport,
                                onSignOut = appState::signOut,
                                onOpenRecipe = appState::openRecipe,
                                backup = BackupPanel(
                                    enabled = appState.backupEnabled,
                                    running = appState.backupRunning,
                                    pendingCount = appState.backupPendingCount,
                                    status = appState.backupStatus,
                                    restoreChecked = appState.restoreChecked,
                                    restorableCount = appState.restorableRecipes.size,
                                    restoreRunning = appState.restoreRunning,
                                    restoreStatus = appState.restoreStatus
                                ),
                                onBackupEnabledChange = appState::enableBackup,
                                onBackUpNow = appState::backUpNow,
                                onRestore = appState::restoreRecipes,
                                onCheckRestore = appState::checkRestorable
                            )
                        }
                    } }
                }
            } }
        }
        // One paywall for the whole app. Second Pass and the cloud-sync cap raise it
        // from ChefAppState, so it appears wherever the chef happens to be.
        if (appState.paywallTrigger.isNotBlank()) {
            ProPaywallDialog(
                trigger = appState.paywallTrigger,
                monthlyPrice = appState.proMonthlyPriceLabel,
                annualPrice = appState.proAnnualPriceLabel,
                lifetimePrice = appState.proLifetimePriceLabel,
                onDismiss = { appState.dismissPaywall() },
                onStartCheckout = { productChoice ->
                    // Dismiss immediately: Play's own checkout sheet covers the screen
                    // next, and entitlement only ever arrives back through the
                    // proEntitlement listener once the backend verifies the purchase.
                    appState.dismissPaywall()
                    (context as? Activity)?.let { appState.startCheckout(productChoice, it) }
                }
            )
        }
        if (appState.checkoutError.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { appState.dismissCheckoutError() },
                title = { Text("Checkout") },
                text = { Text(appState.checkoutError) },
                confirmButton = { TextButton(onClick = { appState.dismissCheckoutError() }) { Text("OK") } }
            )
        }
        if (appState.purchaseProblem.isNotBlank()) {
            AlertDialog(
                onDismissRequest = { appState.dismissPurchaseProblem() },
                title = { Text("ChefVoice Pro is not on yet") },
                text = { Text(appState.purchaseProblem) },
                confirmButton = { TextButton(onClick = { appState.retryPurchaseCheck() }) { Text("Try again") } },
                dismissButton = { TextButton(onClick = { appState.dismissPurchaseProblem() }) { Text("Close") } }
            )
        }
        if (pendingSharedText.isNotBlank() && busyWith.isNotBlank() && !sharedLinkNoticeClosed) {
            AlertDialog(
                onDismissRequest = { sharedLinkNoticeClosed = true },
                title = { Text("Your link is waiting") },
                text = { Text("ChefVoice will open it as soon as you leave $busyWith, so nothing you are doing is lost.") },
                confirmButton = { TextButton(onClick = { sharedLinkNoticeClosed = true }) { Text("OK") } },
                dismissButton = { TextButton(onClick = onSharedTextConsumed) { Text("Forget the link") } }
            )
        }
        if (showHostExitDialog) {
            AlertDialog(
                onDismissRequest = { showHostExitDialog = false },
                title = { Text("You are LIVE") },
                text = { Text("End Live before leaving this screen. Staying keeps your camera and microphone visibly inside the Live room.") },
                confirmButton = {
                    Button(onClick = {
                        showHostExitDialog = false
                        appState.endLiveAndClose()
                    }) { Text("End Live & Leave") }
                },
                dismissButton = { TextButton(onClick = { showHostExitDialog = false }) { Text("Stay Live") } }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LibraryScreen(
    recipes: List<Recipe>,
    cookbook: List<Recipe>,
    isSignedIn: Boolean,
    collections: List<RecipeCollection>,
    activeCollectionId: String,
    onSelectCollection: (String) -> Unit,
    onDeleteCollection: (String) -> Unit,
    shoppingUncheckedCount: Int,
    onShoppingList: () -> Unit,
    onImport: () -> Unit,
    onMealPlan: () -> Unit,
    onOpen: (Recipe) -> Unit,
    onCreate: () -> Unit,
    onCommunity: () -> Unit,
    restoreOfferCount: Int = 0,
    restoreRunning: Boolean = false,
    restoreStatus: String = "",
    onRestore: () -> Unit = {},
    onDismissRestore: () -> Unit = {}
) {
    val search = rememberTextFieldState()
    val query = search.text.toString()
    val searching = query.isNotBlank()
    val shownRecipes = RecipeSearch.filter(recipes, query)
    val shownCookbook = RecipeSearch.filter(cookbook, query)
    // While searching, the box moves to the top and the welcome steps aside. With the welcome
    // still above it, the keyboard covered every result.
    var searchFocused by remember { mutableStateOf(false) }
    val searchOnTop = searching || (searchFocused && WindowInsets.isImeVisible)
    val listState = rememberLazyListState()
    LaunchedEffect(search, listState) {
        snapshotFlow { search.text.toString() }.drop(1).collect { listState.scrollToItem(0) }
    }
    // Leaving search brings the welcome back into view instead of leaving it just above the top.
    var wasOnTop by remember { mutableStateOf(false) }
    LaunchedEffect(searchOnTop) {
        if (wasOnTop && !searchOnTop) listState.scrollToItem(0)
        wasOnTop = searchOnTop
    }
    BackHandler(enabled = searching) { search.clearText() }
    // Everything scrolls, the welcome included: pinned buttons used to keep a third of the
    // screen from the recipes.
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
            if (!searchOnTop) item(key = "welcome") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_brand),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(50.dp).clip(RoundedCornerShape(15.dp))
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("ChefVoice", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Your recipes, your cookbook.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (!searchOnTop) item(key = "capture") { CaptureInvitation(onCreate) }
            if (!searchOnTop) item(key = "shortcuts") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(Icons.Rounded.Link, "Import", "Import from a web address", Modifier.weight(1f), onClick = onImport)
                    ActionTile(
                        Icons.Rounded.ShoppingCart,
                        if (shoppingUncheckedCount > 0) "$shoppingUncheckedCount to buy" else "Shopping",
                        if (shoppingUncheckedCount > 0) "Shopping list, $shoppingUncheckedCount to buy" else "Shopping list",
                        Modifier.weight(1f),
                        onClick = onShoppingList
                    )
                    ActionTile(Icons.Rounded.CalendarMonth, "Meal plan", "Meal plan", Modifier.weight(1f), onClick = onMealPlan)
                }
            }
            if (recipes.isNotEmpty() || cookbook.isNotEmpty() || searching) {
                item(key = "search") {
                    SearchBox(search, "Search recipes or ingredients", Modifier.onFocusChanged { searchFocused = it.isFocused })
                }
            }
            if (restoreOfferCount > 0 || restoreRunning) {
                item {
                    RestoreOfferCard(
                        count = restoreOfferCount,
                        running = restoreRunning,
                        status = restoreStatus,
                        onRestore = onRestore,
                        onDismiss = onDismissRestore
                    )
                }
            }
            if (collections.isNotEmpty()) {
                item {
                    // Filing, not filtering away: "All" is always first and always
                    // returns the whole library, so a collection can never look like
                    // recipes have gone missing.
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(selected = activeCollectionId.isBlank(), onClick = { onSelectCollection("") }, label = { Text("All") })
                        collections.forEach { collection ->
                            val selected = collection.id == activeCollectionId
                            if (selected) {
                                var menuOpen by remember(collection.id) { mutableStateOf(false) }
                                Box {
                                    FilterChip(
                                        selected = true,
                                        onClick = { menuOpen = true },
                                        label = { Text("${collection.name} · ${collection.recipeIds.size}") },
                                        trailingIcon = { Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Collection options") }
                                    )
                                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                        DropdownMenuItem(
                                            text = { Text("Show all recipes") },
                                            onClick = { menuOpen = false; onSelectCollection("") }
                                        )
                                        DropdownMenuItem(
                                            // Deletes the grouping only. Every recipe in
                                            // it stays in the library.
                                            text = { Text("Delete collection (keeps recipes)") },
                                            onClick = { menuOpen = false; onDeleteCollection(collection.id) }
                                        )
                                    }
                                }
                            } else {
                                FilterChip(
                                    selected = false,
                                    onClick = { onSelectCollection(collection.id) },
                                    label = { Text("${collection.name} · ${collection.recipeIds.size}") }
                                )
                            }
                        }
                    }
                }
            }
            item {
                SectionTitle(
                    if (activeCollectionId.isBlank()) "My recipes"
                    else collections.firstOrNull { it.id == activeCollectionId }?.name ?: "My recipes"
                )
            }
            if (recipes.isEmpty()) {
                item {
                    if (activeCollectionId.isNotBlank()) {
                        EmptyState(
                            title = "Nothing filed here yet",
                            body = "Open a recipe and use \"Add to a collection\" to put it in this one."
                        )
                    } else {
                        EmptyState(
                            title = "Your kitchen notebook is empty",
                            body = "Dictate ingredients, record your own chef voice, attach photos or videos, then save your first recipe. Or import one from a web address."
                        )
                    }
                }
            } else if (shownRecipes.isEmpty() && shownCookbook.isEmpty()) {
                item { EmptyState("No match for “${query.trim()}”", "Try a recipe name, a tag or one of its ingredients.") }
            } else if (shownRecipes.isEmpty()) {
                item { Text("None of your own recipes match.") }
            } else {
                items(shownRecipes, key = { "local:${it.id}" }) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { onOpen(recipe) })
                }
            }

            if (!searching || shownCookbook.isNotEmpty()) item { SectionTitle("Saved cookbook") }
            when {
                searching -> items(shownCookbook, key = { "cookbook:${it.id}" }) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { onOpen(recipe) })
                }
                !isSignedIn -> item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Your Community favorites live here", fontWeight = FontWeight.Bold)
                            Text("Sign in, then tap Save on any Community recipe to keep it in your cookbook.")
                            OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { Text("Browse Community") }
                        }
                    }
                }
                cookbook.isEmpty() -> item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("No saved Community recipes yet", fontWeight = FontWeight.Bold)
                            Text("Tap Save on recipes you want to cook again.")
                            OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { Text("Find recipes") }
                        }
                    }
                }
                else -> items(cookbook, key = { "cookbook:${it.id}" }) { recipe ->
                    RecipeCard(recipe = recipe, onClick = { onOpen(recipe) })
                }
            }
    }
}

/** The thing ChefVoice does that other recipe apps do not, and so the first thing on the screen. */
@Composable
private fun CaptureInvitation(onCreate: () -> Unit) {
    Card(
        onClick = onCreate,
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Create a recipe", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("Cook and talk. ChefVoice writes it down.", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.width(14.dp))
            Box(
                Modifier.size(62.dp).background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) { Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(34.dp)) }
        }
    }
}

private fun recipeMinutesLabel(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    if (safe == 0) return "—"
    val hours = safe / 60
    val mins = safe % 60
    return when {
        hours > 0 && mins > 0 -> "${hours}h ${mins}m"
        hours > 0 -> "${hours}h"
        else -> "${mins}m"
    }
}

private fun recipeTimeSummary(recipe: Recipe): String = buildList {
    if (recipe.prepTimeMinutes > 0) add("Prep ${recipeMinutesLabel(recipe.prepTimeMinutes)}")
    if (recipe.cookTimeMinutes > 0) add("Cook ${recipeMinutesLabel(recipe.cookTimeMinutes)}")
    if (recipe.prepTimeMinutes > 0 && recipe.cookTimeMinutes > 0) add("Total ${recipeMinutesLabel(recipe.prepTimeMinutes + recipe.cookTimeMinutes)}")
}.joinToString(" · ")

@Composable
private fun RecipeCard(recipe: Recipe, onClick: () -> Unit) {
    val photo = recipe.media.firstOrNull()
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
    ) {
        if (photo != null) RecipeMediaBanner(photo, Modifier.fillMaxWidth().height(190.dp))
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // Without a picture the card is a slim row, not a picture-sized gap.
            if (photo == null) {
                RecipeThumb(null, 56)
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(recipe.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(
                    "${spokenCount(recipe.ingredients.size, "ingredient")} · ${spokenCount(recipe.steps.size, "step")} · Serves ${recipe.servings}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                recipeTimeSummary(recipe).takeIf { it.isNotBlank() }?.let { IconText(Icons.Rounded.Schedule, it) }
                if (photo != null && recipe.description.isNotBlank()) {
                    Text(recipe.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                if (recipe.voiceClips.isNotEmpty()) IconText(Icons.Rounded.Headphones, "Hear the chef")
            }
            if (recipe.isPublic) {
                Spacer(Modifier.width(10.dp))
                Icon(Icons.Rounded.Public, contentDescription = "Published", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun RecipeMediaBanner(attachment: MediaAttachment, modifier: Modifier = Modifier) {
    MediaPicture(attachment, "Recipe media", modifier)
}

/**
 * The double-tap-to-like heart: pops in, settles, holds, then fades. `trigger`
 * is a counter rather than a boolean so tapping again while it is still
 * playing restarts the animation instead of doing nothing.
 */
@Composable
private fun HeartBurstOverlay(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger == 0) return
    val alpha = remember(trigger) { Animatable(1f) }
    LaunchedEffect(trigger) {
        alpha.snapTo(1f)
        delay(350)
        alpha.animateTo(0f, tween(300))
    }
    // Decoration only: the Like button beside it is what TalkBack announces.
    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = Color.White.copy(alpha = alpha.value), modifier = modifier.size(96.dp))
}

// CreateRecipeScreen was one long scrolling flow covering capture, details,
// ingredients/method, media and save all at once (UI_BRANDING_AUDIT.md #4).
// Splitting it into these progressive steps doesn't change any capture,
// parsing or save logic -- only how much of it is on screen at once.
private enum class CreateRecipeStep(val label: String) {
    CAPTURE("Capture"),
    DETAILS("Recipe Details"),
    INGREDIENTS_METHOD("Ingredients & Method"),
    MEDIA("Media"),
    REVIEW("Review")
}

private fun CreateRecipeStep.next(): CreateRecipeStep? = CreateRecipeStep.values().getOrNull(ordinal + 1)
private fun CreateRecipeStep.previous(): CreateRecipeStep? = CreateRecipeStep.values().getOrNull(ordinal - 1)

@Composable
private fun CreateRecipeStepHeader(step: CreateRecipeStep) {
    val steps = CreateRecipeStep.values()
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            "Step ${step.ordinal + 1} of ${steps.size} · ${step.label}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { (step.ordinal + 1f) / steps.size },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CreateRecipeStepNav(
    step: CreateRecipeStep,
    saveEnabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onSave: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (step.previous() != null) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Back") }
        }
        if (step == CreateRecipeStep.REVIEW) {
            Button(onClick = onSave, enabled = saveEnabled, modifier = Modifier.weight(1f)) { Text("Save recipe") }
        } else {
            Button(onClick = onNext, modifier = Modifier.weight(1f)) { Text("Next") }
        }
    }
}

@Composable
private fun CreateRecipeScreen(authorName: String, onSaved: (Recipe) -> Unit) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var servingsText by remember { mutableStateOf("2") }
    var prepTimeText by remember { mutableStateOf("") }
    var cookTimeText by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }
    val ingredients = remember { mutableStateListOf<Ingredient>() }
    val steps = remember { mutableStateListOf<String>() }
    val media = remember { mutableStateListOf<MediaAttachment>() }
    var cameraMode by remember { mutableStateOf<ChefCameraMode?>(null) }
    val voiceClips = remember { mutableStateListOf<VoiceClip>() }
    val sessionTranscript = remember { mutableStateListOf<TranscriptSegment>() }
    var livePartial by remember { mutableStateOf("") }
    var captureStatus by remember { mutableStateOf("Talk naturally while you cook. ChefVoice will turn the session into an editable recipe draft.") }
    var isSessionCapturing by remember { mutableStateOf(false) }
    var isProcessingSession by remember { mutableStateOf(false) }
    var manualIngredient by remember { mutableStateOf("") }
    var manualStep by remember { mutableStateOf("") }
    var speechTarget by remember { mutableStateOf(SpeechTarget.INGREDIENT) }
    var isRecording by remember { mutableStateOf(false) }
    val recorder = remember { AudioRecorder(context.applicationContext) }
    var previewPlaying by remember { mutableStateOf("") }
    val previewPlayer = remember { AudioPlayer { previewPlaying = it } }
    var wizardStep by remember { mutableStateOf(CreateRecipeStep.CAPTURE) }

    val sessionCapture = remember {
        CookingSessionCapture(
            context = context.applicationContext,
            onSegment = { sessionTranscript.add(it) },
            onPartial = { livePartial = it },
            onStatus = { captureStatus = it }
        )
    }

    fun mergeCookingDraft() {
        val draft = CookingSessionParser.parse(sessionTranscript.toList())
        val ingredientKeys = ingredients.map {
            "${it.quantity}|${it.unit}|${it.name}".lowercase().replace(Regex("\\s+"), " ")
        }.toMutableSet()
        draft.ingredients.forEach { ingredient ->
            val key = "${ingredient.quantity}|${ingredient.unit}|${ingredient.name}"
                .lowercase().replace(Regex("\\s+"), " ")
            if (ingredientKeys.add(key)) ingredients.add(ingredient)
        }

        val stepKeys = steps.map { it.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim() }.toMutableSet()
        draft.steps.forEach { step ->
            val key = step.lowercase().replace(Regex("[^a-z0-9]+"), " ").trim()
            if (key.isNotBlank() && stepKeys.add(key)) steps.add(step)
        }

        // Fills Recipe Details fields the chef hasn't already touched from what the
        // parser detected in this capture -- never overwrites a manual edit, and a
        // field the parser found no evidence for is simply left for the chef to
        // type, same as always.
        val detectedNotes = mutableListOf<String>()
        if (draft.title.isNotBlank() && title.isBlank()) {
            title = draft.title
            detectedNotes.add("title \"${draft.title}\"")
        }
        if (draft.prepMinutes != null && prepTimeText.isBlank()) {
            prepTimeText = draft.prepMinutes.toString()
            detectedNotes.add("${draft.prepMinutes}m prep")
        }
        if (draft.cookMinutes != null && cookTimeText.isBlank()) {
            cookTimeText = draft.cookMinutes.toString()
            detectedNotes.add("${draft.cookMinutes}m cook")
        }
        val detectedSuffix = if (detectedNotes.isNotEmpty()) {
            " Detected ${detectedNotes.joinToString(", ")} -- review in Recipe Details."
        } else {
            ""
        }

        captureStatus = when {
            sessionTranscript.isEmpty() -> "No transcript was returned. Your saved chef voice can still be kept with the recipe."
            draft.ingredients.isEmpty() && draft.steps.isEmpty() -> "Transcript captured. Review it below and add any ingredients or steps ChefVoice missed."
            else -> "Draft ready: ${draft.ingredients.size} ingredient${if (draft.ingredients.size == 1) "" else "s"} and ${draft.steps.size} step${if (draft.steps.size == 1) "" else "s"} detected. Review them below."
        } + detectedSuffix
    }

    fun finishCookingCapture() {
        if (!isSessionCapturing) return
        isSessionCapturing = false
        isProcessingSession = true
        ChefVoiceForegroundService.stop(context)
        sessionCapture.stop { voicePath ->
            if (voicePath != null && voiceClips.none { it.path == voicePath }) {
                voiceClips.add(VoiceClip(path = voicePath, label = "Full cooking session"))
            }
            // Parsing begins only after recognition has gone quiet (or Android signals
            // the segmented session ended), so late ingredient phrases are included.
            mergeCookingDraft()
            isProcessingSession = false
        }
    }

    fun startCookingCapture() {
        if (isRecording) return
        sessionTranscript.clear()
        livePartial = ""
        isProcessingSession = false
        if (sessionCapture.start()) {
            isSessionCapturing = true
            // Only once recognition is actually running: a denied microphone permission
            // or a failed start is not a chef who began narrating.
            ChefAnalytics.recipeCaptureStarted()
            // Hold the microphone open if the chef leaves the app or the screen
            // locks. Without this the session kept running but captured silence.
            ChefVoiceForegroundService.start(context, ChefVoiceForegroundService.MODE_COOKING)
        }
    }

    // A phone propped on the counter should not sleep mid-session.
    KeepScreenOn(enabled = isSessionCapturing || isRecording)

    DisposableEffect(Unit) {
        onDispose {
            ChefVoiceForegroundService.stop(context)
            sessionCapture.close()
            recorder.cancel()
            previewPlayer.stop()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val heard = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (heard.isNotBlank()) {
                when (speechTarget) {
                    SpeechTarget.INGREDIENT -> ingredients.add(IngredientParser.parse(heard))
                    SpeechTarget.STEP -> steps.add(heard.replaceFirstChar { it.titlecase() })
                }
            }
        }
    }

    fun launchSpeech(target: SpeechTarget) {
        speechTarget = target
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (target == SpeechTarget.INGREDIENT) "Say an ingredient, for example: two tablespoons olive oil" else "Say the next recipe step"
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                putStringArrayListExtra(
                    RecognizerIntent.EXTRA_BIASING_STRINGS,
                    arrayListOf(
                        "tablespoon", "tablespoons", "teaspoon", "teaspoons", "tbsp", "tsp",
                        "cup", "cups", "gram", "grams", "ounce", "ounces", "pound", "pounds",
                        "clove", "cloves", "pinch", "salt", "pepper", "olive oil", "butter",
                        "flour", "sugar", "garlic", "onion"
                    )
                )
            }
        }
        runCatching { speechLauncher.launch(intent) }
    }

    fun startRecording() {
        if (recorder.start() != null) {
            isRecording = true
        } else {
            captureStatus = "The microphone is busy. Close any other app that is recording and try again."
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startRecording()
    }

    val sessionPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCookingCapture() else captureStatus = "Microphone permission is required for cooking capture."
    }

    val mediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { copyPickedMedia(context, it) }?.let { media.add(it) }
    }

    if (cameraMode != null) {
        ChefCameraScreen(
            initialMode = cameraMode!!,
            videoEnabled = !isSessionCapturing && !isRecording,
            onCaptured = { media.add(it) },
            onBack = { cameraMode = null }
        )
        return
    }

    Column(Modifier.fillMaxSize()) {
        CreateRecipeStepHeader(wizardStep)
        key(wizardStep) {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (wizardStep) {
                    CreateRecipeStep.CAPTURE -> {
                        item {
                            Text("Create recipe", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            Text("Cook and talk. ChefVoice writes the first draft.")
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(26.dp)
                            ) {
                                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    CaptureMicButton(
                                        listening = isSessionCapturing,
                                        enabled = !isRecording && !isProcessingSession,
                                        label = when {
                                            isProcessingSession -> "Writing your recipe…"
                                            isSessionCapturing -> "Finish & build recipe"
                                            else -> "Start cooking"
                                        }
                                    ) {
                                        if (isSessionCapturing) {
                                            finishCookingCapture()
                                        } else if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            startCookingCapture()
                                        } else {
                                            sessionPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                    Text(captureStatus, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())

                                    if (sessionTranscript.isNotEmpty() || livePartial.isNotBlank()) {
                                        HorizontalDivider()
                                        Text("What ChefVoice heard", fontWeight = FontWeight.SemiBold)
                                        sessionTranscript.takeLast(4).forEach { segment ->
                                            Text("${formatElapsed(segment.elapsedMs)}  ${segment.text}", style = MaterialTheme.typography.bodySmall)
                                        }
                                        if (livePartial.isNotBlank()) {
                                            Text("… $livePartial", style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }
                        if (!isSessionCapturing) item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Say it the way you would to a friend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                listOf("Add 2 teaspoons of salt", "Then sauté the garlic", "Simmer for ten minutes").forEach {
                                    IconText(Icons.Rounded.GraphicEq, "“$it”")
                                }
                                Text(
                                    if (sessionCapture.savesFullSessionVoice) "Your voice is saved with the recipe, so you can always hear how you made it."
                                    else "This phone can write down what you say, but cannot save a whole session's voice. You can still record voice notes in a later step.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("Prefer to type? Tap Next.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    CreateRecipeStep.DETAILS -> {
                        item { SectionTitle("Recipe details") }
                        item {
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                label = { Text("Recipe name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it },
                                label = { Text("Description / chef note") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = servingsText,
                                onValueChange = { servingsText = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text("Servings") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = tagsText,
                                onValueChange = { tagsText = it },
                                label = { Text("Tags") },
                                placeholder = { Text("#bbq, camping, weeknight") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = prepTimeText,
                                    onValueChange = { prepTimeText = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("Prep min") },
                                    placeholder = { Text("Optional") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = cookTimeText,
                                    onValueChange = { cookTimeText = it.filter { ch -> ch.isDigit() }.take(4) },
                                    label = { Text("Cook min") },
                                    placeholder = { Text("Optional") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                            Text("Optional. Timers inside your steps are kept separately.", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    CreateRecipeStep.INGREDIENTS_METHOD -> {
                        item { SectionTitle("Ingredients") }
                        items(ingredients, key = { it.id }) { ingredient ->
                            IngredientRow(
                                ingredient = ingredient,
                                onChange = { updated ->
                                    val index = ingredients.indexOfFirst { it.id == ingredient.id }
                                    if (index >= 0) ingredients[index] = updated
                                },
                                onDelete = { ingredients.removeAll { it.id == ingredient.id } }
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = manualIngredient,
                                    onValueChange = { manualIngredient = it },
                                    label = { Text("Add ingredient") },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                Button(
                                    onClick = {
                                        if (manualIngredient.isNotBlank()) {
                                            ingredients.add(IngredientParser.parse(manualIngredient))
                                            manualIngredient = ""
                                        }
                                    }
                                ) { Text("Add") }
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { launchSpeech(SpeechTarget.INGREDIENT) },
                                enabled = !isSessionCapturing,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconText(Icons.Rounded.Mic, "Dictate one ingredient")
                            }
                        }

                        item { SectionTitle("Method") }
                        items(steps) { step ->
                            val index = steps.indexOf(step)
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("${index + 1}.", fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(step, Modifier.weight(1f))
                                    TextButton(onClick = { steps.remove(step) }) { Text("Remove") }
                                }
                            }
                        }
                        item {
                            OutlinedTextField(
                                value = manualStep,
                                onValueChange = { manualStep = it },
                                label = { Text("Add cooking step") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 2
                            )
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (manualStep.isNotBlank()) {
                                            steps.add(manualStep.trim())
                                            manualStep = ""
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Add step") }
                                OutlinedButton(
                                    onClick = { launchSpeech(SpeechTarget.STEP) },
                                    enabled = !isSessionCapturing,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    IconText(Icons.Rounded.Mic, "Dictate")
                                }
                            }
                        }

                        if (sessionTranscript.isNotEmpty()) {
                            item { SectionTitle("Cooking transcript") }
                            items(sessionTranscript, key = { it.id }) { segment ->
                                Card(Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(12.dp)) {
                                        Text(formatElapsed(segment.elapsedMs), fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.width(10.dp))
                                        Text(segment.text, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    CreateRecipeStep.MEDIA -> {
                        item { SectionTitle("Chef voice") }
                        item {
                            Text("Your own voice stays with the recipe. A recorded cooking session appears here by itself, and you can add short voice notes.")
                        }
                        items(voiceClips, key = { it.id }) { clip ->
                            Card(Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    IconText(Icons.Rounded.Headphones, clip.label, Modifier.weight(1f))
                                    val playing = clip.path.isNotBlank() && clip.path == previewPlaying
                                    TextButton(
                                        onClick = { if (playing) previewPlayer.stop() else previewPlayer.play(clip.path) },
                                        modifier = Modifier.semantics { contentDescription = "${if (playing) "Stop" else "Play"} ${clip.label}" }
                                    ) { Text(if (playing) "Stop" else "Play", modifier = Modifier.clearAndSetSemantics { }) }
                                    TextButton(onClick = {
                                        if (playing) previewPlayer.stop()
                                        voiceClips.removeAll { it.id == clip.id }
                                    }) { Text("Remove") }
                                }
                            }
                        }
                        item {
                            Button(
                                onClick = {
                                    if (isRecording) {
                                        recorder.stop()?.let { voiceClips.add(VoiceClip(path = it, label = "Chef voice ${voiceClips.size + 1}")) }
                                        isRecording = false
                                    } else {
                                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                            startRecording()
                                        } else {
                                            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                },
                                enabled = !isSessionCapturing,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                IconText(if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic, if (isRecording) "Stop & save voice" else "Record a voice note")
                            }
                        }

                        item { SectionTitle("Photos & video") }
                        item {
                            Text("Capture food photos and cooking clips directly inside ChefVoice, or choose something already on your phone.")
                        }
                        item {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { cameraMode = ChefCameraMode.PHOTO },
                                    enabled = !isProcessingSession,
                                    modifier = Modifier.weight(1f)
                                ) { IconText(Icons.Rounded.PhotoCamera, "Take photo") }
                                Button(
                                    onClick = { cameraMode = ChefCameraMode.VIDEO },
                                    enabled = !isSessionCapturing && !isRecording && !isProcessingSession,
                                    modifier = Modifier.weight(1f)
                                ) { IconText(Icons.Rounded.Videocam, "Record video") }
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = {
                                    mediaLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { IconText(Icons.Rounded.Image, "Choose from phone") }
                        }
                        if (isSessionCapturing) {
                            item {
                                Text(
                                    "Photos can be captured while ChefVoice is listening. Finish continuous voice capture before recording video so the microphone stays dedicated to recipe transcription.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        items(media, key = { it.id }) { attachment ->
                            MediaPreview(
                                attachment = attachment,
                                onRemove = { media.removeAll { it.id == attachment.id } }
                            )
                        }
                    }

                    CreateRecipeStep.REVIEW -> {
                        item { SectionTitle("Review") }
                        item { Text("Check everything before saving. Use Back to change anything.", style = MaterialTheme.typography.bodySmall) }
                        item {
                            Card(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(title.ifBlank { "Untitled recipe" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (description.isNotBlank()) Text(description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        "Serves ${servingsText.ifBlank { "2" }}" +
                                            (prepTimeText.toIntOrNull()?.let { " · Prep ${it}m" } ?: "") +
                                            (cookTimeText.toIntOrNull()?.let { " · Cook ${it}m" } ?: ""),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    val reviewTags = parseTagsInput(tagsText)
                                    if (reviewTags.isNotEmpty()) {
                                        Text(reviewTags.joinToString(" ") { "#$it" }, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        item { Text("${ingredients.size} ingredient${if (ingredients.size == 1) "" else "s"}", fontWeight = FontWeight.SemiBold) }
                        items(ingredients, key = { it.id }) { ingredient ->
                            Text("• ${ingredient.displayText()}", style = MaterialTheme.typography.bodySmall)
                        }
                        item { Text("${steps.size} method step${if (steps.size == 1) "" else "s"}", fontWeight = FontWeight.SemiBold) }
                        items(steps) { step ->
                            val index = steps.indexOf(step)
                            Text("${index + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }
                        item {
                            Text(
                                "${media.size} photo/video, ${voiceClips.size} voice clip${if (voiceClips.size == 1) "" else "s"}",
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (title.isBlank() || ingredients.isEmpty()) {
                            item {
                                Text(
                                    if (title.isBlank()) "Add a recipe name before saving." else "Add at least one ingredient before saving.",
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(8.dp)) }
            }
        }
        CreateRecipeStepNav(
            step = wizardStep,
            saveEnabled = title.isNotBlank() && ingredients.isNotEmpty() && !isSessionCapturing && !isProcessingSession,
            onBack = { wizardStep = wizardStep.previous() ?: wizardStep },
            onNext = { wizardStep = wizardStep.next() ?: wizardStep },
            onSave = {
                if (isRecording) {
                    recorder.stop()?.let { voiceClips.add(VoiceClip(path = it, label = "Chef voice ${voiceClips.size + 1}")) }
                    isRecording = false
                }
                onSaved(
                    Recipe(
                        title = title.trim(),
                        description = description.trim(),
                        servings = servingsText.toIntOrNull()?.coerceAtLeast(1) ?: 2,
                        prepTimeMinutes = prepTimeText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        cookTimeMinutes = cookTimeText.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                        ingredients = ingredients.toList(),
                        steps = steps.toList(),
                        stepIds = steps.map { java.util.UUID.randomUUID().toString() },
                        media = media.toList(),
                        voiceClips = voiceClips.toList(),
                        transcript = sessionTranscript.toList(),
                        authorName = authorName,
                        tags = parseTagsInput(tagsText)
                    )
                )
                title = ""
                description = ""
                servingsText = "2"
                prepTimeText = ""
                cookTimeText = ""
                tagsText = ""
                ingredients.clear()
                steps.clear()
                media.clear()
                voiceClips.clear()
                sessionTranscript.clear()
                livePartial = ""
                captureStatus = "Talk naturally while you cook. ChefVoice will turn the session into an editable recipe draft."
                wizardStep = CreateRecipeStep.CAPTURE
            }
        )
    }
}

private fun formatElapsed(elapsedMs: Long): String {
    val totalSeconds = (elapsedMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%02d:%02d".format(minutes, seconds)
}

private fun relativeTime(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return DateUtils.getRelativeTimeSpanString(
        epochMs, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS, DateUtils.FORMAT_ABBREV_RELATIVE
    ).toString()
}

private fun formatCount(count: Int): String {
    val value = count.coerceAtLeast(0)
    return when {
        value < 1000 -> value.toString()
        value < 1_000_000 -> "%.1f".format(value / 1000.0).removeSuffix(".0") + "K"
        else -> "%.1f".format(value / 1_000_000.0).removeSuffix(".0") + "M"
    }
}

@Composable
private fun IngredientRow(ingredient: Ingredient, onChange: (Ingredient) -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ingredient.quantity,
                    onValueChange = { onChange(ingredient.copy(quantity = it)) },
                    label = { Text("Qty") },
                    modifier = Modifier.width(78.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ingredient.unit,
                    onValueChange = { onChange(ingredient.copy(unit = it)) },
                    label = { Text("Unit") },
                    modifier = Modifier.width(88.dp),
                    singleLine = true
                )
                OutlinedTextField(
                    value = ingredient.name,
                    onValueChange = { onChange(ingredient.copy(name = it)) },
                    label = { Text("Ingredient") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            TextButton(onClick = onDelete, modifier = Modifier.align(Alignment.End)) { Text("Remove") }
        }
    }
}

@Composable
private fun MediaPreview(attachment: MediaAttachment, onRemove: (() -> Unit)? = null) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            MediaPicture(attachment, null, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(if (attachment.type == MediaType.VIDEO) "Video" else "Photo")
            }
            if (attachment.type == MediaType.VIDEO) {
                val context = LocalContext.current
                TextButton(onClick = { openVideo(context, attachment) }) { Text("Play") }
            }
            if (onRemove != null) {
                TextButton(onClick = onRemove) { Text("Remove") }
            }
        }
    }
}

private fun openVideo(context: android.content.Context, attachment: MediaAttachment) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        if (attachment.remoteUrl.isNotBlank()) {
            setDataAndType(Uri.parse(attachment.remoteUrl), "video/*")
        } else {
            val file = File(attachment.path)
            if (!file.exists()) return
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
            setDataAndType(uri, "video/*")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
    runCatching { context.startActivity(intent) }
}

@Composable
private fun CommunityBannerAction(icon: ImageVector, label: String, unreadCount: Int = 0, onClick: () -> Unit) {
    Box {
        IconButton(
            onClick = onClick,
            modifier = Modifier.size(48.dp)
                .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                .semantics { contentDescription = if (unreadCount > 0) "$label, $unreadCount unread" else label }
        ) {
            Icon(icon, contentDescription = null, tint = Color.White)
        }
        if (unreadCount > 0) {
            Text(
                if (unreadCount > 99) "99+" else unreadCount.toString(),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd)
                    .background(Color(0xFFD93A22), CircleShape)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
                    .clearAndSetSemantics { }
            )
        }
    }
}

/**
 * What TalkBack says for a count. Icon-only controls describe themselves with words and hide
 * the glyph that is drawn: TalkBack reads an emoji by its Unicode name ("white heart suit",
 * "outbox tray") and says nothing of whether it is liked or saved. Exact, too, where the
 * screen shows "1.2K".
 */
private fun spokenCount(count: Int, one: String, many: String = "${one}s"): String {
    val value = count.coerceAtLeast(0)
    return "$value ${if (value == 1) one else many}"
}

/**
 * The bottom bar. Messages and Notifications have no tab of their own, so their unread count
 * rides on Community, where the banner opens both; before this, a reply that arrived by push
 * left no mark anywhere in the bar. The count is part of what TalkBack reads for the tab.
 */
@Composable
private fun ChefVoiceNavigationBar(selected: Tab, communityUnread: Int, onSelect: (Tab) -> Unit) {
    NavigationBar {
        AndroidPrimaryTabs.forEach { item ->
            val unread = if (item == Tab.COMMUNITY) communityUnread.coerceAtLeast(0) else 0
            NavigationBarItem(
                selected = selected == item,
                onClick = { onSelect(item) },
                // The tab is described once, here. Material already hides the icon (and so
                // the badge inside it) from TalkBack, and the label is hidden below, so the
                // name is never read twice.
                modifier = Modifier.semantics {
                    contentDescription = if (unread > 0) "${item.label}, $unread unread" else item.label
                },
                icon = {
                    BadgedBox(
                        badge = {
                            if (unread > 0) {
                                Badge(containerColor = Color(0xFFD93A22), contentColor = Color.White) {
                                    Text(if (unread > 99) "99+" else unread.toString())
                                }
                            }
                        }
                    ) { Icon(if (selected == item) item.selectedIcon else item.icon, contentDescription = null) }
                },
                label = { Text(item.label, modifier = Modifier.clearAndSetSemantics { }) },
                // Material draws the selected label in secondary; ChefVoice's red is 3.9:1 on
                // the bar, below the 4.5:1 a label needs. primary is 5.1:1.
                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.primary)
            )
        }
    }
}

@Composable
private fun CommunityScreen(
    communityItems: List<com.chefvoice.app.model.CommunityItem>,
    cloudConfigured: Boolean,
    isSignedIn: Boolean,
    signedInUserId: String,
    cloudMessage: String,
    chefSearchResults: List<ChefSearchResult>,
    chefSearchBusy: Boolean,
    chefSearchError: String,
    communityHasMore: Boolean,
    communityLoadingMore: Boolean,
    onLoadMore: () -> Unit,
    isFollowing: (String) -> Boolean,
    onFollowChef: (String) -> Unit,
    onSearchChefs: (String) -> Unit,
    isLiked: (String) -> Boolean,
    isBookmarked: (String) -> Boolean,
    isUserBlocked: (String) -> Boolean,
    onLike: (Recipe) -> Unit,
    onBookmark: (Recipe) -> Unit,
    onOpen: (Recipe) -> Unit,
    onChefProfile: (String) -> Unit,
    onMessageChef: (String, String) -> Unit,
    onReportRecipe: (Recipe) -> Unit,
    onToggleBlock: (String) -> Unit,
    unreadMessageCount: Int,
    unreadNotificationCount: Int,
    onMessages: () -> Unit,
    onNotifications: () -> Unit
) {
    var communityMode by remember { mutableStateOf("discover") }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var appliedSearch by remember { mutableStateOf("") }
    val term = appliedSearch.trim().lowercase(Locale.getDefault())
    val modeItems = if (communityMode == "following") {
        if (isSignedIn) communityItems.filter { isFollowing(it.recipe.authorId) } else emptyList()
    } else communityItems
    val visibleItems = if (term.isBlank()) modeItems else modeItems.filter { item ->
        val recipe = item.recipe
        val profile = item.authorProfile
        if (recipe.tags.any { tagMatchesQuery(it, term) }) return@filter true
        val haystack = buildList {
            add(recipe.title); add(recipe.description); add(recipe.authorName)
            add(profile?.displayName.orEmpty()); add(profile?.bio.orEmpty())
            addAll(profile?.favoriteThings.orEmpty()); addAll(recipe.ingredients.map { it.name })
        }.joinToString(" ").lowercase(Locale.getDefault())
        haystack.contains(term)
    }

    // One list for the whole screen, banner included. The hero and the
    // Following/Discover switch used to sit in a fixed Column above the feed, which
    // held 170dp of artwork on screen permanently and left the dishes -- the reason
    // anyone opens this tab -- scrolling in a short window beneath it. As list items
    // they scroll away with everything else and the feed gets the full screen.
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "community-banner") {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(26.dp)) {
                Box(Modifier.fillMaxWidth().height(170.dp)) {
                    Image(
                        painter = painterResource(R.drawable.chefvoice_community_hero),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xD1190C07), Color(0x33190C07)))))
                    Column(Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                        Text("CHEFVOICE COMMUNITY", color = Color(0xFFFFBD9D), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text("Community", color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.align(Alignment.TopEnd).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CommunityBannerAction(if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search, if (searchExpanded) "Close search" else "Search") {
                            if (searchExpanded) { searchText = ""; appliedSearch = ""; onSearchChefs("") }
                            searchExpanded = !searchExpanded
                        }
                        CommunityBannerAction(Icons.Rounded.Mail, "Messages", unreadMessageCount, onMessages)
                        CommunityBannerAction(Icons.Rounded.Notifications, "Notifications", unreadNotificationCount, onNotifications)
                    }
                }
            }
        }
        item(key = "community-mode") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (communityMode == "following") Button(onClick = { communityMode = "following" }, modifier = Modifier.weight(1f)) { Text("Following") }
                else OutlinedButton(onClick = { communityMode = "following" }, modifier = Modifier.weight(1f)) { Text("Following") }
                if (communityMode == "discover") Button(onClick = { communityMode = "discover" }, modifier = Modifier.weight(1f)) { Text("Discover") }
                else OutlinedButton(onClick = { communityMode = "discover" }, modifier = Modifier.weight(1f)) { Text("Discover") }
            }
        }
        if (searchExpanded) {
            item(key = "community-search") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            label = { Text("Search chefs, dishes or #tags") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Button(onClick = { appliedSearch = searchText.trim(); onSearchChefs(appliedSearch) }, enabled = searchText.trim().length >= 2) { Text("Search") }
                    }
                    if (appliedSearch.isNotBlank()) {
                        TextButton(onClick = { searchText = ""; appliedSearch = ""; onSearchChefs("") }) { Text("Clear search") }
                    }
                }
            }
        }
        if (!cloudConfigured) {
            item(key = "community-demo") {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Text("Community is not available in this build.", Modifier.padding(12.dp))
                }
            }
        }
        if (cloudMessage.isNotBlank()) {
            item(key = "community-cloud-message") { Text(cloudMessage, style = MaterialTheme.typography.bodySmall) }
        }
        if (appliedSearch.length >= 2) {
            item(key = "community-chef-results") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Chefs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    when {
                        chefSearchBusy -> Text("Finding chefs…", style = MaterialTheme.typography.bodySmall)
                        chefSearchError.isNotBlank() -> Text(chefSearchError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        chefSearchResults.isEmpty() -> Text("No chef profiles matched this search.", style = MaterialTheme.typography.bodySmall)
                        else -> chefSearchResults.forEach { result ->
                            val profile = result.profile
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { onChefProfile(profile.uid) },
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    RemoteProfileImage(profile.photoUrl, "${profile.displayName} profile", Modifier.size(54.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(profile.displayName, fontWeight = FontWeight.Bold)
                                        val detail = profile.bio.ifBlank { profile.favoriteThings.take(3).joinToString(" · ") }
                                        if (detail.isNotBlank()) Text(detail, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                                        Text("${result.followerCount} follower${if (result.followerCount == 1L) "" else "s"}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (profile.uid != signedInUserId && isSignedIn) {
                                        TextButton(onClick = { onFollowChef(profile.uid) }) { Text(if (isFollowing(profile.uid)) "Following" else "+ Follow") }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (visibleItems.isEmpty()) {
            item(key = "community-empty") {
                val message = when {
                    communityMode == "following" && !isSignedIn -> "Sign in to see finished dishes from chefs you follow."
                    communityMode == "following" -> "Follow chefs from Discover, Chef Profiles, or Live to build your Following feed."
                    appliedSearch.isNotBlank() -> "No finished dishes match this search."
                    else -> "Publish the first finished dish from your library."
                }
                EmptyState("Nothing here yet", message)
            }
        } else {
            items(visibleItems, key = { it.recipe.id }) { item ->
                val recipe = item.recipe
                val profile = item.authorProfile
                val context = LocalContext.current
                var menuOpen by remember { mutableStateOf(false) }
                var heartTrigger by remember { mutableIntStateOf(0) }
                val canModerate = isSignedIn && recipe.authorId.isNotBlank() && recipe.authorId != signedInUserId
                // Swipe right to save to the cookbook. Only rightward travel is
                // tracked, and like the double-tap above it only ever adds: dragging
                // a dish that is already saved must not quietly unsave it, because
                // the gesture reads as "keep this", not "toggle this".
                val swipeThresholdPx = with(LocalDensity.current) { 110.dp.toPx() }
                var swipeOffset by remember(recipe.id) { mutableFloatStateOf(0f) }
                val swipeShift by animateFloatAsState(swipeOffset, label = "communitySaveSwipe")
                val swipeProgress = (swipeShift / swipeThresholdPx).coerceIn(0f, 1f)
                Box(Modifier.fillMaxWidth()) {
                    if (swipeProgress > 0f) {
                        Row(
                            modifier = Modifier.matchParentSize().padding(start = 24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                if (isBookmarked(recipe.id)) "Already saved" else "Save to cookbook",
                                color = MaterialTheme.colorScheme.primary.copy(alpha = swipeProgress),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth()
                            .offset { IntOffset(swipeShift.roundToInt(), 0) }
                            .pointerInput(recipe.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (swipeOffset >= swipeThresholdPx && !isBookmarked(recipe.id)) onBookmark(recipe)
                                        swipeOffset = 0f
                                    },
                                    onDragCancel = { swipeOffset = 0f },
                                    onHorizontalDrag = { change, delta ->
                                        change.consume()
                                        // Clamped at zero so a left drag never moves the
                                        // card, and just past the threshold so the travel
                                        // stays a hint rather than sliding the dish away.
                                        swipeOffset = (swipeOffset + delta)
                                            .coerceIn(0f, swipeThresholdPx * 1.25f)
                                    }
                                )
                            },
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box(
                            Modifier.fillMaxWidth().height(360.dp).pointerInput(recipe.id) {
                                detectTapGestures(
                                    onTap = { onOpen(recipe) },
                                    // Instagram-style: a double-tap always likes and always
                                    // shows the heart, but never removes an existing like.
                                    onDoubleTap = {
                                        if (!isLiked(recipe.id)) onLike(recipe)
                                        heartTrigger++
                                    }
                                )
                            }
                        ) {
                            val hero = recipe.media.firstOrNull { it.type == MediaType.IMAGE } ?: recipe.media.firstOrNull()
                            if (hero != null) RecipeMediaBanner(hero, Modifier.fillMaxSize())
                            else Box(Modifier.fillMaxSize().background(Color(0xFF6D4C3B)), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp)) }
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.16f)))
                            HeartBurstOverlay(heartTrigger, Modifier.align(Alignment.Center))
                            Row(
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp).background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(24.dp)).clickable(enabled = recipe.authorId.isNotBlank()) { onChefProfile(recipe.authorId) }.padding(horizontal = 7.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RemoteProfileImage(profile?.photoUrl.orEmpty(), "${profile?.displayName ?: recipe.authorName} profile", Modifier.size(36.dp))
                                Spacer(Modifier.width(8.dp)); Text(profile?.displayName?.ifBlank { recipe.authorName } ?: recipe.authorName, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            if (canModerate) {
                                Row(
                                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val following = isFollowing(recipe.authorId)
                                    TextButton(
                                        onClick = { onFollowChef(recipe.authorId) },
                                        modifier = Modifier.background(if (following) Color.Black.copy(alpha = 0.5f) else Color.White, CircleShape),
                                        colors = ButtonDefaults.textButtonColors(contentColor = if (following) Color.White else Color.Black)
                                    ) { Text(if (following) "Following" else "Follow", style = MaterialTheme.typography.labelSmall) }
                                    Box {
                                        TextButton(
                                            onClick = { menuOpen = true },
                                            modifier = Modifier.background(Color.Black.copy(alpha = 0.58f), CircleShape)
                                                .semantics { contentDescription = "More options" }
                                        ) { Icon(Icons.Rounded.MoreHoriz, contentDescription = null, tint = Color.White) }
                                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                            DropdownMenuItem(text = { IconText(Icons.Rounded.Mail, "Message chef") }, onClick = { menuOpen = false; onMessageChef(recipe.authorId, recipe.authorName) })
                                            DropdownMenuItem(text = { IconText(Icons.Rounded.Flag, "Report") }, onClick = { menuOpen = false; onReportRecipe(recipe) })
                                            DropdownMenuItem(
                                                text = { Text(if (isUserBlocked(recipe.authorId)) "Unblock chef" else "Block chef") },
                                                onClick = { menuOpen = false; onToggleBlock(recipe.authorId) }
                                            )
                                        }
                                    }
                                }
                            }
                            // One row, not two opposite corners: the title takes only the width the actions leave,
                            // so a long one wraps and then shortens instead of running under the buttons.
                            Row(
                                modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 14.dp, end = 10.dp, bottom = 10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(Modifier.weight(1f)) {
                                    Column(modifier = Modifier.background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(16.dp)).padding(10.dp)) {
                                        Text(recipe.title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        val posted = relativeTime(recipe.createdAt)
                                        Text(
                                            "${spokenCount(recipe.ingredients.size, "ingredient")} · ${spokenCount(recipe.commentCount, "comment")}${if (posted.isNotBlank()) " · $posted" else ""}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.clearAndSetSemantics {
                                                contentDescription = listOf(
                                                    spokenCount(recipe.ingredients.size, "ingredient"),
                                                    spokenCount(recipe.commentCount, "comment"),
                                                    posted
                                                ).filter { it.isNotBlank() }.joinToString(", ")
                                            }
                                        )
                                        if (recipe.tags.isNotEmpty()) {
                                            Text(recipe.tags.take(3).joinToString(" ") { "#$it" }, color = Color.White, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                                Column(modifier = Modifier.background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(18.dp)), horizontalAlignment = Alignment.CenterHorizontally) {
                                    val liked = isLiked(recipe.id)
                                    val saved = isBookmarked(recipe.id)
                                    TextButton(
                                        onClick = { onLike(recipe) },
                                        modifier = Modifier.semantics {
                                            contentDescription = "Like, ${spokenCount(recipe.likes, "like")}"
                                            stateDescription = if (liked) "Liked" else "Not liked"
                                        }
                                    ) { Column(Modifier.clearAndSetSemantics { }, horizontalAlignment = Alignment.CenterHorizontally) {
                                        val pop by animateFloatAsState(if (liked) 1.18f else 1f, label = "like")
                                        Icon(
                                            if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = null,
                                            tint = if (liked) Color(0xFFFF8A80) else Color.White,
                                            modifier = Modifier.size((24 * pop).dp)
                                        )
                                        Text(formatCount(recipe.likes), color = Color.White, style = MaterialTheme.typography.labelMedium)
                                    } }
                                    TextButton(
                                        onClick = { onOpen(recipe) },
                                        modifier = Modifier.semantics { contentDescription = "Open recipe and comments, ${spokenCount(recipe.commentCount, "comment")}" }
                                    ) { Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null, tint = Color.White) }
                                    TextButton(
                                        onClick = { shareRecipe(context, recipe) },
                                        modifier = Modifier.semantics { contentDescription = "Share recipe" }
                                    ) { Icon(Icons.Rounded.Share, contentDescription = null, tint = Color.White) }
                                    TextButton(
                                        onClick = { onBookmark(recipe) },
                                        modifier = Modifier.semantics {
                                            contentDescription = "Save to cookbook"
                                            stateDescription = if (saved) "Saved" else "Not saved"
                                        }
                                    ) { Icon(if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, contentDescription = null, tint = if (saved) Color(0xFFFFCE87) else Color.White) }
                                }
                            }
                        }
                    }
                }
            }
        }
        if (communityMode == "discover" && term.isBlank() && communityHasMore) {
            item(key = "community-load-more") {
                OutlinedButton(onClick = onLoadMore, enabled = !communityLoadingMore, modifier = Modifier.fillMaxWidth()) {
                    Text(if (communityLoadingMore) "Loading…" else "Load more dishes")
                }
            }
        }
    }
}

@Composable
private fun MessagesScreen(
    conversations: List<DirectConversation>,
    currentUserId: String,
    isSignedIn: Boolean,
    loading: Boolean,
    errorMessage: String,
    readStatusError: String,
    unreadCount: Int,
    isUnread: (DirectConversation) -> Boolean,
    isBlocked: (DirectConversation) -> Boolean,
    cloudMessage: String,
    onOpen: (DirectConversation) -> Unit,
    onCommunity: () -> Unit,
    onProfile: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Messages", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(if (unreadCount > 0) "$unreadCount unread conversation${if (unreadCount == 1) "" else "s"}" else "Private one-to-one conversations with ChefVoice members.")
        Spacer(Modifier.height(12.dp))
        if (!isSignedIn) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sign in to message chefs", fontWeight = FontWeight.Bold)
                    Text("Messages are private to the two ChefVoice accounts in the conversation.")
                    Button(onClick = onProfile, modifier = Modifier.fillMaxWidth()) { Text("Go to Profile") }
                }
            }
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCommunity, modifier = Modifier.weight(1f)) { Text("Find chefs") }
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading -> {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator()
                        Text("Loading private conversations…")
                    }
                }
            }
            errorMessage.isNotBlank() -> {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Messages could not be loaded", fontWeight = FontWeight.Bold)
                        Text(errorMessage)
                        Text("Your cooking capture remains local and unaffected.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            conversations.isEmpty() -> EmptyState("No messages yet", "Open a Community recipe and tap Message chef to start a private conversation.")
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(conversations, key = { it.id }) { conversation ->
                        val unread = isUnread(conversation)
                        val blocked = isBlocked(conversation)
                        Card(Modifier.fillMaxWidth().clickable { onOpen(conversation) }) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Text(conversation.displayNameFor(currentUserId), modifier = Modifier.weight(1f), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    if (blocked) Text("BLOCKED", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                    if (blocked && unread) Spacer(Modifier.width(8.dp))
                                    if (unread) Text("NEW", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                                Text(
                                    conversation.lastMessage.ifBlank { "Start the conversation" },
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (unread) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }
            }
        }
        if (readStatusError.isNotBlank()) Text("Unread status: $readStatusError", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        if (cloudMessage.isNotBlank()) Text(cloudMessage, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun NotificationPreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    // One control, not two: the switch alone was a separate TalkBack stop that announced
    // "On, switch" without saying what it switched. The whole row toggles and is read as
    // its title, subtitle and state.
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

// Internal, not private, so a test can draw a signed-in list: the demo app is signed out.
@Composable
internal fun NotificationsScreen(
    notifications: List<ChefNotification>,
    isSignedIn: Boolean,
    loading: Boolean,
    errorMessage: String,
    unreadCount: Int,
    preferences: NotificationPreferences,
    preferencesReady: Boolean,
    preferencesError: String,
    onPreferencesChange: (NotificationPreferences) -> Unit,
    onOpen: (ChefNotification) -> Unit,
    onDismiss: (ChefNotification) -> Unit,
    onMarkAllRead: () -> Unit,
    onClearRead: () -> Unit
) {
    var settingsExpanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Notifications", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text(if (unreadCount > 0) "$unreadCount new alert${if (unreadCount == 1) "" else "s"}" else "Messages, comments, likes, new followers, and followed-chef Live alerts will appear here.")
            }
            if (unreadCount > 0) TextButton(onClick = onMarkAllRead) { Text("Mark all read") }
        }
        Spacer(Modifier.height(10.dp))
        if (!isSignedIn) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sign in for notifications", fontWeight = FontWeight.Bold)
                    Text("ChefVoice keeps notification activity private to your signed-in account. Sign in from the Profile tab.")
                }
            }
            return@Column
        }
        val enabledPreferenceCount = listOf(preferences.messages, preferences.comments, preferences.likes, preferences.live, preferences.followers, preferences.replies).count { it }
        Card(Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { settingsExpanded = !settingsExpanded }
                        .semantics { stateDescription = if (settingsExpanded) "Expanded" else "Collapsed" }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Notification settings", fontWeight = FontWeight.Bold)
                        Text("$enabledPreferenceCount of 6 activity alerts on · account synced", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(if (settingsExpanded) "▲" else "▼", style = MaterialTheme.typography.labelLarge, modifier = Modifier.clearAndSetSemantics { })
                }
                if (settingsExpanded) {
                    HorizontalDivider()
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Activity alerts", fontWeight = FontWeight.SemiBold)
                        Text("Choose which ChefVoice activity creates an in-app alert and phone notification.", style = MaterialTheme.typography.bodySmall)
                        NotificationPreferenceRow("Messages", "Private message alerts", preferences.messages, preferencesReady) { onPreferencesChange(preferences.copy(messages = it)) }
                        NotificationPreferenceRow("Comments", "Comments on your recipes", preferences.comments, preferencesReady) { onPreferencesChange(preferences.copy(comments = it)) }
                        NotificationPreferenceRow("Likes", "Likes on your recipes", preferences.likes, preferencesReady) { onPreferencesChange(preferences.copy(likes = it)) }
                        NotificationPreferenceRow("Followed chefs Live", "When a chef you follow starts Live", preferences.live, preferencesReady) { onPreferencesChange(preferences.copy(live = it)) }
                        NotificationPreferenceRow("New followers", "When another chef follows you", preferences.followers, preferencesReady) { onPreferencesChange(preferences.copy(followers = it)) }
                        NotificationPreferenceRow("Comment replies", "When someone replies to your recipe comment", preferences.replies, preferencesReady) { onPreferencesChange(preferences.copy(replies = it)) }
                        if (preferencesError.isNotBlank()) Text(preferencesError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        else Text(if (preferencesReady) "All notification types default to ON until you change them." else "Loading account preferences…", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        when {
            loading -> {
                Card(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CircularProgressIndicator()
                        Text("Loading notifications…")
                    }
                }
            }
            errorMessage.isNotBlank() -> {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Notifications could not be loaded", fontWeight = FontWeight.Bold)
                        Text(errorMessage)
                    }
                }
            }
            notifications.isEmpty() -> EmptyState("No notifications yet", "New private messages, recipe activity, follower alerts, and Live alerts from chefs you follow will appear here.")
            else -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(notifications, key = { it.id }) { notification ->
                        val glyph = when (notification.type) {
                            "message" -> Icons.Rounded.Mail
                            "comment" -> Icons.Rounded.ChatBubble
                            "like" -> Icons.Rounded.Favorite
                            "live" -> Icons.Rounded.Sensors
                            "follow" -> Icons.Rounded.PersonAdd
                            "reply" -> Icons.AutoMirrored.Rounded.Reply
                            else -> Icons.Rounded.Notifications
                        }
                        // Swiping either way clears the row. The dismiss is driven off
                        // the settled value rather than vetoed in confirmValueChange,
                        // which Compose has deprecated. Because dismissNotification
                        // removes the row from the list straight away, this state is
                        // disposed with it and a row restored after a failed delete
                        // comes back with a fresh, un-swiped state of its own.
                        val dismissState = rememberSwipeToDismissBoxState()
                        LaunchedEffect(dismissState.currentValue) {
                            if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                onDismiss(notification)
                            }
                        }
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    Modifier.fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                        else -> Alignment.CenterEnd
                                    }
                                ) { Text("Clear", fontWeight = FontWeight.SemiBold) }
                            }
                        ) {
                            Card(Modifier.fillMaxWidth().clickable { onOpen(notification) }) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                                    // The title already says what happened, so the icon is not read out.
                                    Icon(glyph, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(notification.title, modifier = Modifier.weight(1f), fontWeight = if (notification.isUnread) FontWeight.Bold else FontWeight.SemiBold)
                                            if (notification.isUnread) Text("NEW", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                        }
                                        Text(notification.body, style = MaterialTheme.typography.bodyMedium)
                                        // When the alert arrived. Without it a stack of
                                        // similar-looking alerts gave no way to tell a
                                        // minutes-old one from a week-old one.
                                        val stamp = relativeTime(notification.createdAt)
                                        if (stamp.isNotBlank()) {
                                            Text(
                                                stamp,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    // Clearing one alert without touching the rest, for
                                    // chefs who would rather tap than swipe.
                                    IconButton(
                                        onClick = { onDismiss(notification) },
                                        modifier = Modifier.semantics { contentDescription = "Clear notification" }
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    if (notifications.any { !it.isUnread }) {
                        item {
                            TextButton(onClick = onClearRead, modifier = Modifier.fillMaxWidth()) {
                                Text("Clear read notifications")
                            }
                        }
                    }
                    item {
                        Text("ChefVoice keeps recent activity; older notification history is pruned as new activity arrives.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConversationScreen(
    conversation: DirectConversation,
    messages: List<DirectMessage>,
    currentUserId: String,
    otherUserBlocked: Boolean,
    messageBusy: Boolean,
    loading: Boolean,
    errorMessage: String,
    blockStatusError: String,
    cloudMessage: String,
    onBack: () -> Unit,
    onSetBlocked: (Boolean) -> Unit,
    onReportMessage: (DirectMessage) -> Unit,
    onSend: (String, (Boolean) -> Unit) -> Unit
) {
    var text by remember(conversation.id) { mutableStateOf("") }
    var confirmBlock by remember(conversation.id) { mutableStateOf(false) }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.scrollToItem(messages.lastIndex)
    }
    if (confirmBlock) {
        AlertDialog(
            onDismissRequest = { confirmBlock = false },
            title = { Text("Block ${conversation.displayNameFor(currentUserId)}?") },
            text = { Text("You will keep this message history, but neither account will be able to send new private messages in this conversation while the block is active.") },
            confirmButton = {
                Button(onClick = {
                    confirmBlock = false
                    onSetBlocked(true)
                }) { Text("Block chef") }
            },
            dismissButton = { TextButton(onClick = { confirmBlock = false }) { Text("Cancel") } }
        )
    }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(conversation.displayNameFor(currentUserId), maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = { BackButton(onBack) },
            actions = {
                TextButton(
                    enabled = !messageBusy,
                    onClick = {
                        if (otherUserBlocked) onSetBlocked(false) else confirmBlock = true
                    }
                ) { Text(if (otherUserBlocked) "Unblock" else "Block") }
            }
        )
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp)) {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (loading) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                CircularProgressIndicator()
                                Text("Loading messages…")
                            }
                        }
                    }
                } else if (errorMessage.isNotBlank()) {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Conversation could not be loaded", fontWeight = FontWeight.Bold)
                                Text(errorMessage)
                            }
                        }
                    }
                } else if (messages.isEmpty()) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Text("No messages yet. Say hello to start this private conversation.", Modifier.padding(16.dp))
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { message ->
                        val mine = message.senderId == currentUserId
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start) {
                            Card(Modifier.fillMaxWidth(0.84f)) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(if (mine) "You" else message.senderName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                                    Text(message.text)
                                    if (!mine) TextButton(onClick = { onReportMessage(message) }) { Text("Report", color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
            }
            if (otherUserBlocked) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Chef blocked", fontWeight = FontWeight.Bold)
                        Text("Message history stays visible. New private messages are disabled until you unblock this chef.")
                    }
                }
            }
            if (blockStatusError.isNotBlank()) {
                Text("Block status: $blockStatusError", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (cloudMessage.isNotBlank()) Text(cloudMessage, style = MaterialTheme.typography.bodySmall)
            if (!otherUserBlocked) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it.take(2000) },
                        label = { Text("Message") },
                        modifier = Modifier.weight(1f),
                        maxLines = 4
                    )
                    Button(
                        enabled = text.isNotBlank() && !messageBusy,
                        onClick = {
                            val outgoing = text.trim()
                            if (outgoing.isNotBlank()) {
                                onSend(outgoing) { sent -> if (sent) text = "" }
                            }
                        }
                    ) { Text("Send") }
                }
            } else {
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun LiveHubScreen(
    sessions: List<LiveSession>,
    cloudConfigured: Boolean,
    isSignedIn: Boolean,
    liveBusy: Boolean,
    cloudMessage: String,
    signedInUserId: String,
    isFollowing: (String) -> Boolean,
    profileForUid: (String) -> ChefProfile?,
    onStartLive: (String, List<String>) -> Unit,
    onOpenLive: (LiveSession) -> Unit,
    onChefProfile: (String) -> Unit,
    onProfile: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }
    var searchText by remember { mutableStateOf("") }
    val orderedSessions = sessions.sortedWith(compareByDescending<LiveSession> { isFollowing(it.hostId) }.thenByDescending { it.startedAt })
    val searchTerm = searchText.trim().lowercase(Locale.getDefault())
    val visibleSessions = if (searchTerm.isBlank()) orderedSessions else orderedSessions.filter { session ->
        if (session.tags.any { tagMatchesQuery(it, searchTerm) }) return@filter true
        listOf(session.title, session.hostName).joinToString(" ").lowercase(Locale.getDefault()).contains(searchTerm)
    }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("ChefVoice Live", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Chefs you follow are shown first. Follow once and ChefVoice can alert you when they go Live.")
        Spacer(Modifier.height(10.dp))
        if (!cloudConfigured) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) { Text("Live is not available in this build.", Modifier.padding(14.dp)) }
        } else if (!isSignedIn) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Browse active Lives now. Sign in to host, watch, follow, chat and react.", Modifier.weight(1f))
                    TextButton(onClick = onProfile) { Text("Sign in") }
                }
            }
        } else {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Start a Live", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = title, onValueChange = { title = it.take(80) }, label = { Text("What are you cooking?") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = tagsText, onValueChange = { tagsText = it }, label = { Text("Tags, e.g. italian, baking") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Button(enabled = !liveBusy, onClick = { onStartLive(title, parseTagsInput(tagsText)) }, modifier = Modifier.fillMaxWidth()) { Text(if (liveBusy) "Starting…" else "Go Live") }
                }
            }
        }
        if (cloudMessage.isNotBlank()) Text(cloudMessage, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(14.dp))
        Text("Live now", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (orderedSessions.isNotEmpty()) {
            OutlinedTextField(value = searchText, onValueChange = { searchText = it }, label = { Text("Search chefs, dishes or #tags") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(8.dp))
        }
        if (orderedSessions.isEmpty()) {
            EmptyState("Nobody is live yet", "When a chef starts cooking Live, the session appears here.")
        } else if (visibleSessions.isEmpty()) {
            EmptyState("No matching Lives", "Try a different chef name or tag.")
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(visibleSessions, key = { it.id }) { session ->
                    val profile = profileForUid(session.hostId)
                    Card(Modifier.fillMaxWidth().clickable { onOpenLive(session) }) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RemoteProfileImage(profile?.photoUrl.orEmpty(), "${session.hostName} profile", Modifier.size(46.dp).clickable { onChefProfile(session.hostId) })
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f).clickable { onChefProfile(session.hostId) }) {
                                    Text(profile?.displayName?.ifBlank { session.hostName } ?: session.hostName, fontWeight = FontWeight.Bold)
                                    Text(if (session.hostId == signedInUserId) "You · LIVE" else if (isFollowing(session.hostId)) "Following · LIVE" else "View Chef Profile · LIVE", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Text(session.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            if (session.tags.isNotEmpty()) {
                                Text(session.tags.take(3).joinToString(" ") { "#$it" }, style = MaterialTheme.typography.bodySmall)
                            }
                            Text(
                                "♥ ${session.heartCount} · 🔥 ${session.fireCount} · 👏 ${session.clapCount}",
                                modifier = Modifier.clearAndSetSemantics { contentDescription = liveReactionSummary(session) }
                            )
                            Button(onClick = { onOpenLive(session) }, modifier = Modifier.fillMaxWidth()) { Text("Watch Live") }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiveRoomScreen(
    session: LiveSession,
    comments: List<LiveComment>,
    isSignedIn: Boolean,
    isHost: Boolean,
    signedInUserId: String,
    hostProfile: ChefProfile?,
    isFollowing: Boolean,
    canFollow: Boolean,
    liveBusy: Boolean,
    cloudMessage: String,
    onBack: () -> Unit,
    onEnd: () -> Unit,
    onHostReady: () -> Unit,
    onFollow: () -> Unit,
    onOpenHostProfile: () -> Unit,
    onComment: (String) -> Unit,
    onReact: (String) -> Unit
) {
    var commentText by remember(session.id) { mutableStateOf("") }
    val isLive = session.status == "LIVE"
    val hostStarting = isHost && session.status == "STARTING"
    Scaffold(topBar = {
        TopAppBar(title = { Text(session.title, maxLines = 1, overflow = TextOverflow.Ellipsis) }, navigationIcon = { BackButton(onBack) }, actions = { if (isHost && (isLive || hostStarting)) TextButton(enabled = !liveBusy, onClick = onEnd) { Text("End") } })
    }) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).padding(horizontal = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth()) {
                        when {
                            isHost && (isLive || hostStarting) -> WebRtcLiveHostPanel(sessionId = session.id, hostUid = signedInUserId, onReady = onHostReady)
                            isLive && isSignedIn -> WebRtcLiveViewerPanel(sessionId = session.id, viewerUid = signedInUserId)
                            else -> Box(Modifier.fillMaxWidth().height(300.dp).background(Color.Black), contentAlignment = Alignment.Center) {
                                Text(if (isLive) "Sign in to watch Live" else "This Live has ended", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(
                            modifier = Modifier.align(Alignment.TopStart).padding(10.dp)
                                .background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(24.dp))
                                .clickable(enabled = session.hostId.isNotBlank() && !isHost) { onOpenHostProfile() }
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RemoteProfileImage(hostProfile?.photoUrl.orEmpty(), "${session.hostName} profile", Modifier.size(36.dp))
                            Spacer(Modifier.width(7.dp))
                            Column {
                                Text(hostProfile?.displayName?.ifBlank { session.hostName } ?: session.hostName, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(if (isLive) "LIVE" else "ENDED", color = Color.White, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        if (canFollow) {
                            TextButton(
                                onClick = onFollow,
                                modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).background(Color.Black.copy(alpha = 0.62f), RoundedCornerShape(22.dp))
                            ) { Text(if (isFollowing) "Following" else "+ Follow", color = Color.White, fontWeight = FontWeight.Bold) }
                        }
                        if (isHost) {
                            Column(
                                Modifier.align(Alignment.CenterEnd).padding(10.dp).background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(18.dp)).padding(8.dp)
                                    .clearAndSetSemantics { contentDescription = "Reactions: ${liveReactionSummary(session)}" },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("♥ ${session.heartCount}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("🔥 ${session.fireCount}", color = Color.White, fontWeight = FontWeight.Bold)
                                Text("👏 ${session.clapCount}", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else if (isLive && isSignedIn) {
                            LiveReactionButtons(
                                session = session,
                                onReact = onReact,
                                modifier = Modifier.align(Alignment.CenterEnd).padding(10.dp).background(Color.Black.copy(alpha = 0.58f), RoundedCornerShape(18.dp))
                            )
                        }
                    }
                }
            }
            item { SectionTitle("Live chat") }
            if (comments.isEmpty()) item { Text("No live comments yet.") }
            else items(comments, key = { it.id }) { comment -> Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(12.dp)) { Text(comment.authorName, fontWeight = FontWeight.SemiBold); Text(comment.text) } } }
            if (isLive && isSignedIn) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = commentText, onValueChange = { commentText = it.take(500) }, label = { Text("Say something") }, modifier = Modifier.weight(1f))
                        Spacer(Modifier.width(8.dp))
                        Button(enabled = commentText.isNotBlank(), onClick = { onComment(commentText); commentText = "" }) { Text("Send") }
                    }
                }
            } else if (isLive) item { Text("Sign in to join Live chat and reactions.") }
            if (cloudMessage.isNotBlank()) item { Text(cloudMessage, style = MaterialTheme.typography.bodySmall) }
            if (isHost && isLive) item { Button(enabled = !liveBusy, onClick = onEnd, modifier = Modifier.fillMaxWidth()) { Text(if (liveBusy) "Ending…" else "End Live session") } }
            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

private fun liveReactionSummary(session: LiveSession): String =
    "${spokenCount(session.heartCount, "heart")}, ${spokenCount(session.fireCount, "fire reaction")}, ${spokenCount(session.clapCount, "clap")}"

/**
 * A viewer's reactions. Drawn, each is an emoji and a number; read aloud they were the emoji's
 * Unicode name and a number, with nothing saying that tapping sends one. Internal so the
 * navigation tests can check what TalkBack is told without starting a WebRTC viewer.
 */
@Composable
internal fun LiveReactionButtons(session: LiveSession, onReact: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        listOf(
            Triple("heart", "♥ ${session.heartCount}", "Send a heart, ${spokenCount(session.heartCount, "heart")}"),
            Triple("fire", "🔥 ${session.fireCount}", "Send fire, ${spokenCount(session.fireCount, "fire reaction")}"),
            Triple("clap", "👏 ${session.clapCount}", "Send applause, ${spokenCount(session.clapCount, "clap")}")
        ).forEach { (reaction, drawn, spoken) ->
            TextButton(onClick = { onReact(reaction) }, modifier = Modifier.semantics { contentDescription = spoken }) {
                Text(drawn, color = Color.White, modifier = Modifier.clearAndSetSemantics { })
            }
        }
    }
}

private fun voiceClipsForDisplay(clips: List<VoiceClip>): List<VoiceClip> {
    if (clips.isEmpty()) return emptyList()
    val fullSessions = clips.filter { it.label.equals("Full cooking session", ignoreCase = true) }
    val preferredFull = fullSessions.maxWithOrNull(
        compareBy<VoiceClip> { it.remoteUrl.isNotBlank() }
            .thenBy { it.createdAt }
    )
    return clips.filterNot { it.label.equals("Full cooking session", ignoreCase = true) } +
        listOfNotNull(preferredFull)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeDetailScreen(
    recipe: Recipe,
    isOwned: Boolean,
    isLiked: Boolean,
    isBookmarked: Boolean,
    isFollowing: Boolean,
    canFollow: Boolean,
    canMessage: Boolean,
    authorProfile: ChefProfile?,
    comments: List<RecipeComment>,
    focusedCommentId: String,
    isSignedIn: Boolean,
    signedInUserId: String,
    cloudMessage: String,
    secondPassAvailable: Boolean,
    secondPassBusy: Boolean,
    secondPassMessage: String,
    recipeMutationBusy: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onPublish: () -> Unit,
    onUnpublish: () -> Unit,
    onDelete: () -> Unit,
    onAddMedia: (MediaAttachment) -> Unit,
    onRemoveMedia: (String) -> Unit,
    onRemoveIngredient: (String) -> Unit,
    onRemoveStep: (String) -> Unit,
    onUpdateTimes: (Int, Int) -> Unit,
    onUpdateTags: (List<String>) -> Unit,
    onCook: () -> Unit,
    playingVoice: String,
    onPlayVoice: (String) -> Unit,
    onStopVoice: () -> Unit,
    onLike: () -> Unit,
    onBookmark: () -> Unit,
    onFollow: () -> Unit,
    onAuthorProfile: () -> Unit,
    onMessage: () -> Unit,
    onReportRecipe: () -> Unit,
    onReportComment: (RecipeComment) -> Unit,
    onComment: (String) -> Unit,
    onReply: (RecipeComment, String) -> Unit,
    onRunSecondPass: () -> Unit,
    onAcceptSecondPass: (String) -> Unit,
    onKeepSecondPass: (String) -> Unit,
    onAcceptSecondPassMethod: (String) -> Unit,
    onKeepSecondPassMethod: (String) -> Unit,
    collections: List<RecipeCollection>,
    collectionIdsForRecipe: Set<String>,
    onSetInCollection: (String, Boolean) -> Unit,
    onCreateCollection: (String) -> String,
    view: RecipeView,
    onViewChange: (RecipeView) -> Unit,
    onAddToShoppingList: (Double) -> Unit,
    onOpenShoppingList: () -> Unit,
    shoppingMessage: String,
    onDismissShoppingMessage: () -> Unit,
    importNotice: String,
    onDismissImportNotice: () -> Unit,
    gathered: Set<String>,
    onGathered: (String, Boolean) -> Unit,
    onClearGathered: () -> Unit,
    canPlan: Boolean,
    onPlan: (java.time.LocalDate, com.chefvoice.app.model.Meal) -> Unit
) {
    // A recording started here stops when the chef leaves this recipe, for Cook or anywhere else.
    // So does a shopping message, which would otherwise turn up on the next recipe opened.
    DisposableEffect(recipe.id) { onDispose { onStopVoice(); onDismissShoppingMessage() } }
    var commentText by remember(recipe.id) { mutableStateOf("") }
    var replyTarget by remember(recipe.id) { mutableStateOf<RecipeComment?>(null) }
    var replyText by remember(recipe.id) { mutableStateOf("") }
    var showDeleteConfirm by remember(recipe.id) { mutableStateOf(false) }
    var mediaEditMode by remember(recipe.id) { mutableStateOf(false) }
    var prepTimeText by remember(recipe.id) { mutableStateOf(recipe.prepTimeMinutes.takeIf { it > 0 }?.toString().orEmpty()) }
    var cookTimeText by remember(recipe.id) { mutableStateOf(recipe.cookTimeMinutes.takeIf { it > 0 }?.toString().orEmpty()) }
    var tagsText by remember(recipe.id) { mutableStateOf(recipe.tags.joinToString(", ") { "#$it" }) }
    var pendingMediaStepId by remember(recipe.id) { mutableStateOf("") }
    // Serving scaling and unit conversion are a **view** over the saved recipe.
    // Nothing here writes back: the chef narrated these amounts, and a stepper on a
    // screen must not quietly become the record of what they said. The view lives in
    // ChefAppState (recipeView), so the cook-along reads the same amounts.
    val viewServings = view.servings
    val measurementSystem = view.system
    var showCollectionPicker by remember(recipe.id) { mutableStateOf(false) }
    var showImportedPublishConfirm by remember(recipe.id) { mutableStateOf(false) }
    var showPlanDialog by remember(recipe.id) { mutableStateOf(false) }
    var plannedMessage by remember(recipe.id) { mutableStateOf("") }
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    // The page shows its own large title; the bar takes over once that has scrolled away.
    val titleInBar by remember(recipe.id) { derivedStateOf { listState.firstVisibleItemIndex > 1 } }
    val servingFactor = view.factor(recipe)
    val shownIngredients = remember(recipe, view) { view.ingredients(recipe) }
    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { copyPickedMedia(context, it) }?.let { onAddMedia(it.copy(stepId = pendingMediaStepId)) }
        pendingMediaStepId = ""
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { copyPickedMedia(context, it) }?.let { onAddMedia(it.copy(stepId = pendingMediaStepId)) }
        pendingMediaStepId = ""
    }
    fun pickPhoto(stepId: String = "") {
        pendingMediaStepId = stepId
        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    fun pickVideo(stepId: String = "") {
        pendingMediaStepId = stepId
        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }
    Scaffold(topBar = {
        TopAppBar(
            title = { if (titleInBar) Text(recipe.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            navigationIcon = { BackButton(onBack) },
            actions = {
                if (isOwned) TextButton(onClick = {
                    if (mediaEditMode) {
                        onUpdateTimes(prepTimeText.toIntOrNull() ?: 0, cookTimeText.toIntOrNull() ?: 0)
                        onUpdateTags(parseTagsInput(tagsText))
                    }
                    mediaEditMode = !mediaEditMode
                }) {
                    if (mediaEditMode) Text("Done") else IconText(Icons.Rounded.Edit, "Edit")
                }
            }
        )
    }) { padding ->
        val recipeLevelMedia = recipe.media.filter { it.stepId.isBlank() }
        LazyColumn(
            state = listState,
            modifier = Modifier.padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (importNotice.isNotBlank()) {
                // Shown until dismissed rather than as a passing status line: the chef
                // is being asked to check the recipe against its source, and a message
                // that fades or hides in small print would not get that done.
                item(key = "import-notice") {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Imported recipe", fontWeight = FontWeight.SemiBold)
                            Text(importNotice, style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = onDismissImportNotice) { Text("Got it") }
                        }
                    }
                }
            }
            if (recipeLevelMedia.isNotEmpty() && !mediaEditMode) {
                item(key = "hero") { RecipeHero(recipeLevelMedia, recipe.title) { openVideo(context, it) } }
            }
            item(key = "heading") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        recipe.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.semantics { heading() }
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("By ${recipe.authorName}", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (canFollow) {
                            TextButton(onClick = onFollow) {
                                IconText(if (isFollowing) Icons.Rounded.Check else Icons.Rounded.PersonAdd, if (isFollowing) "Following" else "Follow")
                            }
                        }
                    }
                    if (recipe.description.isNotBlank()) Text(recipe.description, style = MaterialTheme.typography.bodyLarge)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FactChip(Icons.Rounded.Groups, "Serves ${recipe.servings}")
                        if (recipe.prepTimeMinutes > 0) FactChip(Icons.Rounded.Schedule, "Prep ${recipeMinutesLabel(recipe.prepTimeMinutes)}")
                        if (recipe.cookTimeMinutes > 0) FactChip(Icons.Rounded.LocalFireDepartment, "Cook ${recipeMinutesLabel(recipe.cookTimeMinutes)}")
                        FactChip(Icons.Rounded.Restaurant, spokenCount(recipe.steps.size, "step"))
                    }
                    if (recipe.tags.isNotEmpty() && !mediaEditMode) {
                        Text(recipe.tags.joinToString("   ") { "#$it" }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    if (authorProfile != null && !isOwned) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClickLabel = "View chef profile") { onAuthorProfile() }) {
                            ChefProfileSummaryCard(authorProfile)
                        }
                    }
                    if (canMessage) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(onClick = onMessage, modifier = Modifier.weight(1f)) {
                                IconText(Icons.Rounded.Mail, "Message chef", maxLines = 1)
                            }
                            TextButton(onClick = onReportRecipe) { Text("Report recipe", color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            }
            if (!mediaEditMode) item(key = "actions") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ActionTile(
                        if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        if (recipe.likes > 0) formatCount(recipe.likes) else "Like",
                        "Like, ${spokenCount(recipe.likes, "like")}",
                        Modifier.weight(1f),
                        selected = isLiked,
                        state = if (isLiked) "Liked" else "Not liked"
                    ) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onLike() }
                    if (recipe.authorId.isNotBlank()) ActionTile(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        if (isBookmarked) "Saved" else "Save",
                        "Save to cookbook",
                        Modifier.weight(1f),
                        selected = isBookmarked,
                        state = if (isBookmarked) "Saved" else "Not saved"
                    ) { haptics.performHapticFeedback(HapticFeedbackType.LongPress); onBookmark() }
                    ActionTile(Icons.Rounded.Share, "Share", "Share recipe", Modifier.weight(1f), onClick = onShare)
                    if (canPlan) ActionTile(Icons.Rounded.CalendarMonth, "Plan", "Add to meal plan", Modifier.weight(1f)) { showPlanDialog = true }
                    if (isOwned) {
                        val inCollections = collections.filter { collectionIdsForRecipe.contains(it.id) }
                        ActionTile(
                            Icons.Rounded.Folder,
                            "Collect",
                            "Add to a collection",
                            Modifier.weight(1f),
                            selected = inCollections.isNotEmpty(),
                            state = if (inCollections.isEmpty()) "In no collection" else "In " + inCollections.joinToString(", ") { it.name }
                        ) { showCollectionPicker = true }
                    }
                }
            }
            if (plannedMessage.isNotBlank()) {
                item(key = "planned") {
                    Text(plannedMessage, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
            }
            if (isOwned && mediaEditMode) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Recipe times", fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = prepTimeText, onValueChange = { prepTimeText = it.filter { ch -> ch.isDigit() }.take(4) }, label = { Text("Prep min") }, modifier = Modifier.weight(1f), singleLine = true)
                                OutlinedTextField(value = cookTimeText, onValueChange = { cookTimeText = it.filter { ch -> ch.isDigit() }.take(4) }, label = { Text("Cook min") }, modifier = Modifier.weight(1f), singleLine = true)
                            }
                            Text("Leave blank if unknown. Total time is shown automatically when both are set.", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(
                                value = tagsText,
                                onValueChange = { tagsText = it },
                                label = { Text("Tags") },
                                placeholder = { Text("#bbq, camping, weeknight") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                        }
                    }
                }
            }

            if (isOwned && mediaEditMode) {
                item { SectionTitle("Photos & video") }
                run {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Add media to the whole recipe", fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { pickPhoto() }, modifier = Modifier.weight(1f)) { Text("+ Photo") }
                                    OutlinedButton(onClick = { pickVideo() }, modifier = Modifier.weight(1f)) { Text("+ Video") }
                                }
                                Text("Step-specific media can be added beside each Method step below.", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
                items(recipeLevelMedia, key = { "recipe-media:${it.id}" }) { attachment ->
                    MediaPreview(attachment, onRemove = if (isOwned && mediaEditMode) {{ onRemoveMedia(attachment.id) }} else null)
                }
            }

            item { Button(onClick = onCook, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { IconText(Icons.Rounded.Restaurant, "Cook this recipe") } }

            // Only where there is a recording to check, or a check to read: on every other recipe
            // this stood between the photo and the ingredients to say it could not be used.
            val showReview = secondPassAvailable || secondPassBusy || recipe.secondPass != null || secondPassMessage.isNotBlank()
            if (showReview) item { SectionTitle("ChefVoice Review") }
            if (showReview) item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "ChefVoice can listen to your recording again and point out anything it may have misheard. " +
                                "Nothing changes unless you say so. Works on recordings up to ${SecondPassLimits.MAX_REVIEW_MINUTES} minutes.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        when {
                            !secondPassAvailable -> Text(
                                "The recording for this recipe is not on this phone, so it cannot be checked again.",
                                style = MaterialTheme.typography.bodySmall
                            )
                            !isSignedIn -> {
                                OutlinedButton(
                                    enabled = false,
                                    onClick = {},
                                    modifier = Modifier.fillMaxWidth()
                                ) { IconText(Icons.Rounded.AutoAwesome, "Check my recording") }
                                Text(
                                    "Sign in on Profile first. Your recording stays private to your account.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            else -> {
                                OutlinedButton(
                                    enabled = !secondPassBusy,
                                    onClick = onRunSecondPass,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        when {
                                            secondPassBusy -> "Listening to your recording…"
                                            recipe.secondPass != null -> "Check my recording again"
                                            else -> "Check my recording"
                                        }
                                    )
                                }
                            }
                        }

                        if (secondPassMessage.isNotBlank()) {
                            Text(secondPassMessage, style = MaterialTheme.typography.bodySmall)
                        }

                        recipe.secondPass?.let { result ->
                            Text(
                                "Model: ${result.model} · Ingredients ${result.confirmedCount} confirmed / ${result.issues.size} review · Method ${result.methodConfirmedCount} confirmed / ${result.methodIssues.size} review",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            recipe.secondPass?.let { result ->
                if (result.transcript.isNotBlank()) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("ChefVoice Review transcript", fontWeight = FontWeight.Bold)
                                Text(result.transcript)
                            }
                        }
                    }
                }

                item {
                    Text("Ingredient review", fontWeight = FontWeight.Bold)
                }

                if (result.issues.isEmpty()) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Text(
                                "No ingredient disagreements need review. ${result.confirmedCount} ingredient${if (result.confirmedCount == 1) "" else "s"} confirmed.",
                                Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(result.issues, key = { it.id }) { issue ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(issue.title, fontWeight = FontWeight.Bold)
                                Text(issue.detail)
                                Text(
                                    "${(issue.confidence * 100.0).roundToInt()}% review confidence",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (issue.suggested != null || issue.type == "remove-live-artifact") {
                                        Button(
                                            onClick = { onAcceptSecondPass(issue.id) },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                when {
                                                    issue.type != "remove-live-artifact" -> "Use ChefVoice Review"
                                                    issue.title == "Superseded quantity" -> "Remove old quantity"
                                                    else -> "Remove artifact"
                                                }
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onKeepSecondPass(issue.id) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Keep current") }
                                }
                            }
                        }
                    }
                }

                item {
                    Text("Method review", fontWeight = FontWeight.Bold)
                }

                if (result.methodIssues.isEmpty()) {
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Text(
                                "No method disagreements need review. ${result.methodConfirmedCount} method step${if (result.methodConfirmedCount == 1) "" else "s"} confirmed.",
                                Modifier.padding(14.dp)
                            )
                        }
                    }
                } else {
                    items(result.methodIssues, key = { "method:${it.id}" }) { issue ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                Text(issue.title, fontWeight = FontWeight.Bold)
                                Text(issue.detail)
                                Text(
                                    "${(issue.confidence * 100.0).roundToInt()}% review confidence",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!issue.suggestedStep.isNullOrBlank()) {
                                        Button(
                                            onClick = { onAcceptSecondPassMethod(issue.id) },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Use ChefVoice Review") }
                                    }
                                    OutlinedButton(
                                        onClick = { onKeepSecondPassMethod(issue.id) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Keep current") }
                                }
                            }
                        }
                    }
                }
            }

            item { SectionTitle("Ingredients") }
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Serves $viewServings", fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (servingFactor == 1.0) "As the chef cooked it"
                                    else "Scaled from ${recipe.servings} · the saved recipe is unchanged",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            OutlinedButton(
                                enabled = viewServings > 1,
                                onClick = { onViewChange(view.copy(servings = (viewServings - 1).coerceAtLeast(1))) },
                                modifier = Modifier.semantics { contentDescription = "Fewer servings" }
                            ) { Text("−", modifier = Modifier.clearAndSetSemantics { }) }
                            Spacer(Modifier.width(6.dp))
                            OutlinedButton(
                                enabled = viewServings < 99,
                                onClick = { onViewChange(view.copy(servings = (viewServings + 1).coerceAtMost(99))) },
                                modifier = Modifier.semantics { contentDescription = "More servings" }
                            ) { Text("+", modifier = Modifier.clearAndSetSemantics { }) }
                        }
                        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                            MeasurementSystem.entries.forEachIndexed { index, system ->
                                SegmentedButton(
                                    selected = measurementSystem == system,
                                    onClick = { onViewChange(view.copy(system = system)) },
                                    shape = SegmentedButtonDefaults.itemShape(index, MeasurementSystem.entries.size),
                                    // No tick: it took the room the words need on a narrow phone.
                                    icon = {},
                                    label = {
                                        Text(
                                            when (system) {
                                                MeasurementSystem.AS_WRITTEN -> "As written"
                                                MeasurementSystem.METRIC -> "Metric"
                                                MeasurementSystem.IMPERIAL -> "Imperial"
                                            },
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                )
                            }
                        }
                        if (measurementSystem != MeasurementSystem.AS_WRITTEN) {
                            Text(
                                "Units ChefVoice cannot convert without guessing — a cup of flour is not a cup of honey — stay exactly as the chef said them.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        OutlinedButton(
                            onClick = { onAddToShoppingList(servingFactor) },
                            modifier = Modifier.fillMaxWidth()
                        ) { IconText(Icons.Rounded.ShoppingCart, "Add to shopping list") }
                        if (shoppingMessage.isNotBlank()) {
                            // Adding to the list used to confirm and then leave the chef
                            // to find the list themselves, which is a long way back:
                            // Recipes tab, then the shopping button. The confirmation
                            // now carries the way there.
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(shoppingMessage, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                                TextButton(onClick = onOpenShoppingList) { Text("View list") }
                                TextButton(onClick = onDismissShoppingMessage) { Text("OK") }
                            }
                        }
                    }
                }
            }
            items(shownIngredients, key = { "ingredient:${it.id}" }) { ingredient ->
                if (isOwned && mediaEditMode) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("• ${ingredient.displayText()}", Modifier.weight(1f))
                        TextButton(onClick = { onRemoveIngredient(ingredient.id) }) { Text("Remove") }
                    }
                } else {
                    val done = ingredient.id in gathered
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .toggleable(value = done, role = Role.Checkbox) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onGathered(ingredient.id, it)
                            }
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = done, onCheckedChange = null, modifier = Modifier.padding(horizontal = 8.dp))
                        Text(
                            ingredient.displayText(),
                            style = MaterialTheme.typography.bodyLarge,
                            textDecoration = if (done) TextDecoration.LineThrough else null,
                            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (!mediaEditMode && shownIngredients.any { it.id in gathered }) {
                item(key = "clear-ticks") { TextButton(onClick = onClearGathered) { Text("Clear ticks") } }
            }

            item { SectionTitle("Method") }
            items(recipe.steps.withIndex().toList(), key = { "method:${recipe.stepIdAt(it.index)}" }) { indexed ->
                val stepId = recipe.stepIdAt(indexed.index)
                val stepMedia = recipe.media.filter { it.stepId == stepId }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row {
                            Box(
                                Modifier.size(30.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) { Text("${indexed.index + 1}", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold) }
                            Spacer(Modifier.width(12.dp))
                            Text(indexed.value, Modifier.weight(1f).padding(top = 3.dp), style = MaterialTheme.typography.bodyLarge)
                        }
                        stepMedia.forEach { attachment ->
                            MediaPreview(attachment, onRemove = if (isOwned && mediaEditMode) {{ onRemoveMedia(attachment.id) }} else null)
                        }
                        if (isOwned && mediaEditMode) {
                            TextButton(onClick = { onRemoveStep(stepId) }, modifier = Modifier.align(Alignment.End)) { Text("Remove step") }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { pickPhoto(stepId) }, modifier = Modifier.weight(1f)) { Text("+ Photo") }
                                OutlinedButton(onClick = { pickVideo(stepId) }, modifier = Modifier.weight(1f)) { Text("+ Video") }
                            }
                        }
                    }
                }
            }

            val displayVoiceClips = voiceClipsForDisplay(recipe.voiceClips)
            if (displayVoiceClips.isNotEmpty()) {
                item { SectionTitle("Original chef voice") }
                items(displayVoiceClips, key = { it.id }) { clip ->
                    val location = clip.playableLocation()
                    val playing = location.isNotBlank() && location == playingVoice
                    val fromCloud = clip.remoteUrl.isNotBlank()
                    OutlinedButton(
                        enabled = location.isNotBlank(),
                        onClick = { if (playing) onStopVoice() else onPlayVoice(location) },
                        modifier = Modifier.fillMaxWidth().semantics {
                            contentDescription = "${if (playing) "Stop" else "Play"} ${clip.label}${if (fromCloud) ", from the cloud" else ""}"
                        }
                    ) {
                        IconText(
                            if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            "${if (playing) "Stop" else "Play"} ${clip.label}",
                            Modifier.clearAndSetSemantics { }
                        )
                    }
                }
            }

            if (recipe.transcript.isNotEmpty()) {
                item { SectionTitle("Cooking transcript") }
                items(recipe.transcript, key = { it.id }) { segment ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp)) {
                            Text(formatElapsed(segment.elapsedMs), fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.width(10.dp))
                            Text(segment.text, Modifier.weight(1f))
                        }
                    }
                }
            }

            item { HorizontalDivider() }
            if (recipe.isPublic && recipe.createdAt > 0) item { Text("Published ${relativeTime(recipe.createdAt)}", style = MaterialTheme.typography.bodySmall) }
            if (recipe.authorId.isNotBlank()) {
                item { SectionTitle("Comments · ${recipe.commentCount}") }
                val rootComments = comments.filter { it.parentCommentId.isBlank() }
                if (rootComments.isEmpty()) {
                    item { Text("No comments yet. Be the first to talk about this recipe.") }
                } else {
                    rootComments.forEach { comment ->
                        item(key = "comment:${comment.id}") {
                            val highlighted = focusedCommentId == comment.id
                            Card(Modifier.fillMaxWidth(), colors = if (highlighted) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer) else CardDefaults.cardColors()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(comment.authorName, fontWeight = FontWeight.Bold)
                                    Text(comment.text)
                                    if (isSignedIn) {
                                        Row {
                                            TextButton(onClick = { replyTarget = comment; replyText = "" }) { Text("Reply") }
                                            if (comment.authorId != signedInUserId && comment.authorId.isNotBlank()) TextButton(onClick = { onReportComment(comment) }) { Text("Report", color = MaterialTheme.colorScheme.error) }
                                        }
                                    }
                                }
                            }
                        }
                        val replies = comments.filter { it.parentCommentId == comment.id }
                        replies.forEach { reply ->
                            item(key = "reply:${reply.id}") {
                                val highlighted = focusedCommentId == reply.id
                                Card(Modifier.fillMaxWidth().padding(start = 28.dp), colors = if (highlighted) CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer) else CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(reply.authorName, fontWeight = FontWeight.Bold)
                                        if (reply.replyToName.isNotBlank()) Text("Reply to ${reply.replyToName}", style = MaterialTheme.typography.bodySmall)
                                        Text(reply.text)
                                        if (isSignedIn && reply.authorId != signedInUserId) TextButton(onClick = { onReportComment(reply) }) { Text("Report", color = MaterialTheme.colorScheme.error) }
                                    }
                                }
                            }
                        }
                    }
                }
                replyTarget?.let { target ->
                    item {
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Replying to ${target.authorName}", fontWeight = FontWeight.SemiBold)
                                    TextButton(onClick = { replyTarget = null; replyText = "" }) { Text("Cancel") }
                                }
                                OutlinedTextField(value = replyText, onValueChange = { replyText = it.take(800) }, label = { Text("Write a reply") }, modifier = Modifier.fillMaxWidth())
                                Button(enabled = replyText.isNotBlank(), onClick = { onReply(target, replyText); replyTarget = null; replyText = "" }, modifier = Modifier.fillMaxWidth()) { Text("Post reply") }
                            }
                        }
                    }
                }
                if (isSignedIn) {
                    item {
                        OutlinedTextField(
                            value = commentText,
                            onValueChange = { commentText = it.take(800) },
                            label = { Text("Add a comment") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Button(
                            enabled = commentText.isNotBlank(),
                            onClick = { onComment(commentText); commentText = "" },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Post comment") }
                    }
                } else {
                    item { Text("Sign in on Profile to like, comment, follow and bookmark.") }
                }
            }
            if (cloudMessage.isNotBlank()) item { Text(cloudMessage, style = MaterialTheme.typography.bodySmall) }
            if (isOwned) {
                if (recipe.isPublic && recipe.communityUpdatePending) {
                    item {
                        Button(enabled = !recipeMutationBusy, onClick = onPublish, modifier = Modifier.fillMaxWidth()) { IconText(Icons.Rounded.Public, "Update Community") }
                    }
                }
                item {
                    if (recipe.isPublic) {
                        OutlinedButton(enabled = !recipeMutationBusy, onClick = onUnpublish, modifier = Modifier.fillMaxWidth()) { Text(if (recipeMutationBusy) "Updating…" else "Remove from Community") }
                    } else {
                        Button(
                            enabled = !recipeMutationBusy,
                            // An imported recipe is allowed to be published, but never by
                            // accident: the method came from someone else's page.
                            onClick = { if (recipe.importedFrom.isNotBlank()) showImportedPublishConfirm = true else onPublish() },
                            modifier = Modifier.fillMaxWidth()
                        ) { IconText(Icons.Rounded.Public, "Publish to Community") }
                    }
                }
                item { TextButton(enabled = !recipeMutationBusy, onClick = { showDeleteConfirm = true }, modifier = Modifier.fillMaxWidth()) { Text(if (recipeMutationBusy) "Deleting…" else "Delete recipe") } }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
    if (showPlanDialog) {
        PlanRecipeDialog(recipe.title, viewServings, onDismiss = { showPlanDialog = false }) { day, meal ->
            onPlan(day, meal)
            showPlanDialog = false
            plannedMessage = "Planned for ${meal.label.lowercase(Locale.ROOT)} on ${day.format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))}."
        }
    }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete recipe?") },
            text = { Text(if (recipe.authorId.isNotBlank()) "ChefVoice will delete the cloud/Community recipe first. Only after that succeeds will it remove the recipe from this phone." else "This local recipe will be removed from this phone. This cannot be undone.") },
            confirmButton = { Button(onClick = { showDeleteConfirm = false; onDelete() }) { Text("Delete recipe") } },
            dismissButton = { TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }
    if (showImportedPublishConfirm) {
        AlertDialog(
            onDismissRequest = { showImportedPublishConfirm = false },
            title = { Text("Publish an imported recipe?") },
            text = {
                Text(
                    "This recipe was imported from ${RecipeUrl.displayHost(recipe.importedFrom)}.\n\n" +
                        "Publishing it puts another site's method on your Community profile under your " +
                        "name. Keep the \"Source:\" credit in the description, and only publish it if " +
                        "you are happy to share it."
                )
            },
            confirmButton = {
                Button(onClick = { showImportedPublishConfirm = false; onPublish() }) { Text("Publish anyway") }
            },
            dismissButton = { TextButton(onClick = { showImportedPublishConfirm = false }) { Text("Keep it private") } }
        )
    }
    if (showCollectionPicker) {
        var newCollectionName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCollectionPicker = false },
            title = { Text("Collections") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Collections are your own filing of your own recipes, kept on this phone.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    collections.forEach { collection ->
                        val isIn = collectionIdsForRecipe.contains(collection.id)
                        Row(
                            Modifier.fillMaxWidth().toggleable(value = isIn, role = Role.Checkbox) { onSetInCollection(collection.id, it) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(collection.name, Modifier.weight(1f))
                            Checkbox(checked = isIn, onCheckedChange = null)
                        }
                    }
                    if (collections.isEmpty()) {
                        Text("No collections yet. Name one below.", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newCollectionName,
                            onValueChange = { newCollectionName = it.take(60) },
                            label = { Text("New collection") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        TextButton(
                            enabled = newCollectionName.isNotBlank(),
                            onClick = {
                                val id = onCreateCollection(newCollectionName)
                                // Creating one from here means the chef wants this
                                // recipe in it; making them then toggle it on would be
                                // a second step for something they already asked for.
                                if (id.isNotBlank()) onSetInCollection(id, true)
                                newCollectionName = ""
                            }
                        ) { Text("Add") }
                    }
                }
            },
            confirmButton = { Button(onClick = { showCollectionPicker = false }) { Text("Done") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CookingScreen(
    recipe: Recipe,
    view: RecipeView,
    onBack: () -> Unit,
    playingVoice: String,
    onPlayVoice: (String) -> Unit,
    onStopVoice: () -> Unit
) {
    // Leaving the cook-along stops the chef's voice, as leaving the recipe screen does.
    DisposableEffect(recipe.id) { onDispose { onStopVoice() } }
    var stepIndex by remember(recipe.id) { mutableIntStateOf(0) }
    val step = recipe.steps.getOrNull(stepIndex)
    // The amounts the chef was reading on the recipe screen: its servings and units carry over.
    val shownIngredients = remember(recipe, view) { view.ingredients(recipe) }
    // Matched against the saved names (StepIngredients); shown in the chef's view of them.
    val stepIngredients = remember(step, recipe.ingredients, shownIngredients) {
        StepIngredients.indicesIn(step.orEmpty(), recipe.ingredients).mapNotNull { shownIngredients.getOrNull(it) }
    }
    val viewNote = remember(recipe, view) { cookViewNote(recipe, view) }
    var allIngredientsOpen by remember(recipe.id) { mutableStateOf(false) }
    val scroll = rememberScrollState()
    // A new step starts at its first word, whatever the chef had scrolled down to.
    LaunchedEffect(stepIndex) { scroll.scrollTo(0) }
    val speakerContext = LocalContext.current
    val speaker = remember { RecipeSpeaker(speakerContext) }
    var readAloud by remember { mutableStateOf(false) }
    // Bumped to re-speak the same step when the chef asks for it again, which a plain
    // key on stepIndex cannot do because the index has not changed.
    var repeatTrigger by remember(recipe.id) { mutableIntStateOf(0) }
    DisposableEffect(Unit) { onDispose { speaker.shutdown() } }
    LaunchedEffect(stepIndex, readAloud, repeatTrigger) {
        if (readAloud) speaker.speak(step.orEmpty()) else speaker.stop()
    }

    // ---- Timers -------------------------------------------------------------
    // Offered only for durations the chef actually stated in this step. A step with
    // no stated duration simply has no timer, rather than a guessed one.
    val stepTimers = remember(step) { StepTimers.timersIn(step.orEmpty()) }
    var runningTimerLabel by remember(recipe.id) { mutableStateOf("") }
    var remainingSeconds by remember(recipe.id) { mutableIntStateOf(0) }
    var timerPaused by remember(recipe.id) { mutableStateOf(false) }
    var timerFinished by remember(recipe.id) { mutableStateOf(false) }
    // Keyed into the countdown so that starting a timer always restarts it, even when
    // it is the same duration that just finished. Without this, re-running "20 minutes"
    // on the same step would leave the effect keyed on an unchanged label and the clock
    // would sit there showing 20:00 and never move.
    var timerRun by remember(recipe.id) { mutableIntStateOf(0) }

    fun startTimer(timer: StepTimer) {
        runningTimerLabel = timer.label
        remainingSeconds = timer.totalSeconds
        timerPaused = false
        timerFinished = false
        timerRun++
    }

    fun clearTimer() {
        runningTimerLabel = ""
        remainingSeconds = 0
        timerPaused = false
        timerFinished = false
    }

    LaunchedEffect(timerRun, timerPaused) {
        if (runningTimerLabel.isBlank() || timerPaused) return@LaunchedEffect
        while (remainingSeconds > 0) {
            delay(1000)
            if (timerPaused) return@LaunchedEffect
            remainingSeconds--
        }
        if (remainingSeconds <= 0 && runningTimerLabel.isNotBlank()) {
            timerFinished = true
            // The chef's hands are busy and they may not be looking at the screen, so
            // the timer says so out loud as well as showing it.
            speaker.speak("Timer finished. $runningTimerLabel is up.")
        }
    }

    // The screen must not sleep mid-recipe with a timer running and the chef's hands
    // covered in flour.
    KeepScreenOn(enabled = true)

    // ---- Hands-free ---------------------------------------------------------
    var handsFree by remember(recipe.id) { mutableStateOf(false) }
    var handsFreeStatus by remember(recipe.id) { mutableStateOf("") }
    val lastStepIndex = recipe.steps.lastIndex
    // The listener is created once and must outlive recomposition, but what a command
    // should do depends on values that change with every step -- above all stepTimers,
    // which is recomputed from the current step. A lambda captured directly into
    // remember would freeze those at the first composition, so "start timer" would
    // silently keep offering step one's duration for the whole recipe. Routing through
    // rememberUpdatedState keeps the listener stable while the behaviour stays current.
    val handleCommand by rememberUpdatedState<(CookCommand) -> Unit> { command ->
        when (command) {
            CookCommand.NEXT -> if (stepIndex < lastStepIndex) stepIndex++
            CookCommand.PREVIOUS -> if (stepIndex > 0) stepIndex--
            // Repeat says the current step again; it no longer doubles as the way to
            // switch reading on, which is what "read out loud" is for.
            CookCommand.REPEAT -> repeatTrigger++
            CookCommand.READ_ALOUD -> {
                if (readAloud) repeatTrigger++ else readAloud = true
            }
            CookCommand.STOP_READING -> readAloud = false
            CookCommand.START_TIMER -> stepTimers.firstOrNull()?.let { startTimer(it) }
            CookCommand.STOP_TIMER -> clearTimer()
            CookCommand.STOP_LISTENING -> handsFree = false
        }
    }
    val commandListener = remember {
        CookCommandListener(
            context = speakerContext,
            onCommand = { command -> handleCommand(command) },
            onStatus = { handsFreeStatus = it }
        )
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) {
            handsFree = false
            handsFreeStatus = "Hands-free needs microphone permission."
        }
    }
    LaunchedEffect(handsFree) {
        if (handsFree) {
            if (ContextCompat.checkSelfPermission(speakerContext, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED
            ) {
                micPermission.launch(Manifest.permission.RECORD_AUDIO)
            } else if (!commandListener.start()) {
                handsFree = false
            }
        } else {
            commandListener.stop()
        }
    }
    DisposableEffect(Unit) { onDispose { commandListener.stop() } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(recipe.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onBack) }
            )
        },
        // Next is the biggest thing on the screen and sits where a thumb lands, in a dock that
        // never scrolls away (audit F21). It used to share a row with Previous, at the same size,
        // below the step: a long step pushed both off the bottom of a screen that did not scroll.
        bottomBar = {
            if (recipe.steps.isNotEmpty()) {
                CookingStepDock(
                    canGoBack = stepIndex > 0,
                    isLastStep = stepIndex >= recipe.steps.lastIndex,
                    onPrevious = { if (stepIndex > 0) stepIndex-- },
                    onNext = { if (stepIndex < recipe.steps.lastIndex) stepIndex++ }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().verticalScroll(scroll).padding(20.dp)
        ) {
            if (recipe.steps.isEmpty()) {
                Text("No cooking steps were added to this recipe.", style = MaterialTheme.typography.headlineSmall)
            } else {
                Text("STEP ${stepIndex + 1} OF ${recipe.steps.size}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(8.dp))
                val stepProgress by animateFloatAsState((stepIndex + 1f) / recipe.steps.size, tween(300), label = "cookProgress")
                LinearProgressIndicator(progress = { stepProgress }, modifier = Modifier.fillMaxWidth().height(6.dp).clearAndSetSemantics { })
                Spacer(Modifier.height(14.dp))
                // TalkBack reads the new step when Next or a spoken command changes it, unless the
                // step is already being read out loud.
                Text(
                    step.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.semantics { if (!readAloud) liveRegion = LiveRegionMode.Polite }
                )
                if (stepIngredients.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("In this step", style = MaterialTheme.typography.labelLarge, modifier = Modifier.semantics { heading() })
                            stepIngredients.forEach { ingredient ->
                                Text("• ${ingredient.displayText()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                            }
                            if (viewNote.isNotBlank()) Text(viewNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                val activeStepMedia = recipe.media.filter { it.stepId == recipe.stepIdAt(stepIndex) }
                if (activeStepMedia.isNotEmpty()) {
                    Spacer(Modifier.height(14.dp))
                    activeStepMedia.take(2).forEach { MediaPreview(it) }
                    if (activeStepMedia.size > 2) Text("+${activeStepMedia.size - 2} more media item${if (activeStepMedia.size - 2 == 1) "" else "s"}", style = MaterialTheme.typography.bodySmall)
                }

                if (runningTimerLabel.isNotBlank()) {
                    Spacer(Modifier.height(18.dp))
                    Card(
                        Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (timerFinished) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                if (timerFinished) "$runningTimerLabel is up" else runningTimerLabel,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                StepTimers.formatClock(remainingSeconds),
                                style = MaterialTheme.typography.displaySmall,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (!timerFinished) {
                                    OutlinedButton(onClick = { timerPaused = !timerPaused }, modifier = Modifier.weight(1f)) {
                                        Text(if (timerPaused) "Resume" else "Pause")
                                    }
                                }
                                OutlinedButton(onClick = { clearTimer() }, modifier = Modifier.weight(1f)) {
                                    Text(if (timerFinished) "Clear" else "Cancel")
                                }
                            }
                        }
                    }
                } else if (stepTimers.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    Text("Timers from this step", style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        stepTimers.take(3).forEach { timer ->
                            OutlinedButton(onClick = { startTimer(timer) }) {
                                IconText(Icons.Rounded.Timer, timer.label)
                            }
                        }
                    }
                }

                // Always one tap away, because "In this step" only lists what a step names outright.
                if (shownIngredients.isNotEmpty()) {
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = { allIngredientsOpen = !allIngredientsOpen },
                        modifier = Modifier.fillMaxWidth().semantics {
                            stateDescription = if (allIngredientsOpen) "Expanded" else "Collapsed"
                        }
                    ) { Text("All ingredients (${shownIngredients.size})") }
                    if (allIngredientsOpen) {
                        Column(Modifier.padding(top = 8.dp, start = 6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            shownIngredients.forEach { Text("• ${it.displayText()}", style = MaterialTheme.typography.bodyLarge) }
                            if (viewNote.isNotBlank()) Text(viewNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { readAloud = !readAloud }, modifier = Modifier.fillMaxWidth()) {
                    IconText(Icons.AutoMirrored.Rounded.VolumeUp, if (readAloud) "Reading aloud — tap to stop" else "Read steps aloud")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(onClick = { handsFree = !handsFree }, modifier = Modifier.fillMaxWidth()) {
                    IconText(Icons.Rounded.Mic, if (handsFree) "Hands-free on — tap to stop" else "Hands-free")
                }
                if (handsFreeStatus.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(handsFreeStatus, style = MaterialTheme.typography.bodySmall)
                } else if (handsFree) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Say \"next\", \"back\", \"read out loud\", \"repeat\", \"start timer\" or \"stop listening\". " +
                            "Nothing you say here is recorded or saved.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (recipe.voiceClips.isNotEmpty()) {
                    val location = recipe.voiceClips.first().playableLocation()
                    val playing = location.isNotBlank() && location == playingVoice
                    Spacer(Modifier.height(18.dp))
                    OutlinedButton(
                        onClick = { if (playing) onStopVoice() else onPlayVoice(location) },
                        modifier = Modifier.fillMaxWidth().semantics {
                            contentDescription = if (playing) "Stop chef's voice" else "Play chef's voice"
                        }
                    ) { IconText(if (playing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow, if (playing) "Stop chef's voice" else "Play chef's voice", Modifier.clearAndSetSemantics { }) }
                }
            }
        }
    }
}

/**
 * Previous and Next for a chef reading at arm's length with their hands in a bowl: both 72dp
 * tall, Next about twice as wide. On the last step Next stays where it is, disabled. A Done
 * button in its place would end the cook-along, and any timer running in it, on the tap after
 * the last Next.
 */
@Composable
private fun CookingStepDock(canGoBack: Boolean, isLastStep: Boolean, onPrevious: () -> Unit, onNext: () -> Unit) {
    Surface(tonalElevation = 3.dp, shadowElevation = 6.dp) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Narrow on purpose, so it keeps little of Material's 24dp padding a side: with all of
            // it, a 360dp phone clipped the label to "Previou". Neither label is held to one line,
            // so large text wraps instead of being cut off.
            OutlinedButton(
                enabled = canGoBack,
                onClick = onPrevious,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp),
                modifier = Modifier.weight(0.45f).heightIn(min = 72.dp)
            ) { Text("Previous", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center) }
            Button(
                enabled = !isLastStep,
                onClick = onNext,
                modifier = Modifier.weight(1f).heightIn(min = 72.dp)
            ) { Text(if (isLastStep) "Last step" else "Next step", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) }
        }
    }
}

/**
 * Says what the amounts beside a step are when they are not the recipe as written. The step is
 * never rewritten, so "add two cups of flour" still says two cups at double servings, and the
 * chef has to be told which of the two to trust. Same words as the PWA's cookViewNote.
 */
private fun cookViewNote(recipe: Recipe, view: RecipeView): String {
    val base = recipe.servings.coerceAtLeast(1)
    val parts = listOfNotNull(
        if (view.servings != base) "for ${view.servings} serving${if (view.servings == 1) "" else "s"} (the chef cooked $base)" else null,
        when (view.system) {
            MeasurementSystem.METRIC -> "in metric"
            MeasurementSystem.IMPERIAL -> "in imperial"
            MeasurementSystem.AS_WRITTEN -> null
        }
    )
    return if (parts.isEmpty()) "" else "Amounts ${parts.joinToString(", ")}. The step reads as the chef said it."
}

/**
 * The shopping list, built from the structured ingredients the parser already
 * produced, so a chef never retypes what they narrated.
 *
 * Ticked lines stay on the list rather than disappearing, because a chef in a shop
 * wants to see what they have already put in the basket, not watch it vanish. They
 * are cleared explicitly, in one go, when the shop is done.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShoppingListScreen(
    items: List<ShoppingItem>,
    message: String,
    onBack: () -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onRemove: (String) -> Unit,
    onClearChecked: () -> Unit,
    onClearAll: () -> Unit,
    onShare: () -> Unit,
    onDismissMessage: () -> Unit
) {
    // What was said here ("Cleared everything…") is about this list, not the recipe opened next.
    DisposableEffect(Unit) { onDispose { onDismissMessage() } }
    var showClearConfirm by remember { mutableStateOf(false) }
    val remaining = items.count { !it.checked }
    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Shopping list") },
            navigationIcon = { BackButton(onBack) }
        )
    }) { padding ->
        Column(Modifier.padding(padding).padding(16.dp).fillMaxSize()) {
            Text(
                if (items.isEmpty()) "Nothing on the list yet"
                else "$remaining to buy · ${items.size - remaining} in the basket",
                style = MaterialTheme.typography.bodyMedium
            )
            if (message.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(message, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = onDismissMessage) { Text("OK") }
                }
            }
            Spacer(Modifier.height(12.dp))
            if (items.isEmpty()) {
                EmptyState(
                    title = "Your shopping list is empty",
                    body = "Open any recipe and tap \"Add to shopping list\". Ingredients arrive already measured, and matching lines are added together for you."
                )
            } else {
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.id }) { item ->
                        // Same pattern as the Notifications list: act on the settled
                        // value, and let the row's removal dispose this state with it.
                        val dismissState = rememberSwipeToDismissBoxState()
                        LaunchedEffect(dismissState.currentValue) {
                            if (dismissState.currentValue != SwipeToDismissBoxValue.Settled) {
                                onRemove(item.id)
                            }
                        }
                        SwipeToDismissBox(
                            state = dismissState,
                            backgroundContent = {
                                Box(
                                    Modifier.fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 20.dp),
                                    contentAlignment = when (dismissState.dismissDirection) {
                                        SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                        else -> Alignment.CenterEnd
                                    }
                                ) { Text("Remove", fontWeight = FontWeight.SemiBold) }
                            }
                        ) {
                            Card(Modifier.fillMaxWidth()) {
                                // One TalkBack stop per line: the row and its tick box were two,
                                // and the box on its own did not say which line it ticked.
                                Row(
                                    Modifier.fillMaxWidth()
                                        .toggleable(value = item.checked, role = Role.Checkbox) { onToggle(item.id, it) }
                                        .semantics { stateDescription = if (item.checked) "In the basket" else "To buy" }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = item.checked, onCheckedChange = null)
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            item.displayText(),
                                            fontWeight = if (item.checked) FontWeight.Normal else FontWeight.SemiBold,
                                            textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                                            color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                        if (item.recipeTitle.isNotBlank()) {
                                            Text(
                                                item.recipeTitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) { IconText(Icons.Rounded.Share, "Share") }
                    OutlinedButton(
                        enabled = items.any { it.checked },
                        onClick = onClearChecked,
                        modifier = Modifier.weight(1f)
                    ) { Text("Clear basket") }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = { showClearConfirm = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Empty the whole list")
                }
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Empty the shopping list?") },
            text = { Text("Every line is removed, including ones you have not bought yet. Your recipes are not affected.") },
            confirmButton = { Button(onClick = { showClearConfirm = false; onClearAll() }) { Text("Empty list") } },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") } }
        )
    }
}
/**
 * Recipe import from a web address. All of the work is in [ChefAppState.importRecipeFromUrl]
 * and the `importer` package; this only collects the link and shows what happened.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecipeImportScreen(
    initialAddress: String,
    busy: Boolean,
    message: String,
    onImport: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    // A shared link is filled in, not fetched: the chef sees where it goes and taps Import.
    var address by remember(initialAddress) {
        mutableStateOf((RecipeUrl.normalize(initialAddress) as? com.chefvoice.app.importer.UrlResult.Ok)?.url ?: initialAddress)
    }

    fun submit() {
        if (busy || address.isBlank()) return
        focusManager.clearFocus()
        onImport(address)
    }

    Scaffold(topBar = {
        TopAppBar(
            title = { Text("Import a recipe") },
            navigationIcon = { BackButton(onBack) }
        )
    }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Paste a link to a recipe, or use Share in your browser and pick ChefVoice. " +
                    "It is saved as a private recipe you can edit.",
                style = MaterialTheme.typography.bodyMedium
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Recipe web address") },
                placeholder = { Text("https://…") },
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { submit() }),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    enabled = !busy,
                    onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val pasted = clipboard.primaryClip
                            ?.takeIf { it.itemCount > 0 }
                            ?.getItemAt(0)
                            ?.coerceToText(context)
                            ?.toString()
                        if (!pasted.isNullOrBlank()) address = pasted.trim()
                    }
                ) { Text("Paste") }
                Button(
                    onClick = { submit() },
                    enabled = !busy && address.isNotBlank(),
                    modifier = Modifier.weight(1f)
                ) { Text(if (busy) "Reading the page…" else "Import recipe") }
            }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            if (message.isNotBlank()) {
                Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Text(
                "Works with most recipe websites. The recipe stays private until you choose to publish it, " +
                    "and it keeps a link back to the original page.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PublicChefProfileScreen(
    uid: String,
    profile: ChefProfile?,
    followerCount: Long,
    recipes: List<Recipe>,
    isFollowing: Boolean,
    isSelf: Boolean,
    isSignedIn: Boolean,
    loading: Boolean,
    activeLive: LiveSession?,
    isBlocked: Boolean,
    onBack: () -> Unit,
    onFollow: () -> Unit,
    onMessage: () -> Unit,
    onReport: () -> Unit,
    onToggleBlock: () -> Unit,
    onWatchLive: (LiveSession) -> Unit,
    onOpenRecipe: (Recipe) -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { TextButton(onClick = onBack) { Text("← Back") } }
        item {
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column {
                    RemoteProfileImage(profile?.coverPhotoUrl.orEmpty(), "Chef cover", Modifier.fillMaxWidth().height(170.dp))
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RemoteProfileImage(profile?.photoUrl.orEmpty(), "Chef profile", Modifier.size(82.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(profile?.displayName?.ifBlank { "Chef" } ?: if (loading) "Loading chef…" else "Chef", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            if (!profile?.bio.isNullOrBlank()) Text(profile!!.bio, style = MaterialTheme.typography.bodyMedium, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(Modifier.padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        Column { Text("$followerCount", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text("Followers", style = MaterialTheme.typography.bodySmall) }
                        Column { Text("${recipes.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text("Recipes", style = MaterialTheme.typography.bodySmall) }
                    }
                    if (!profile?.favoriteThings.isNullOrEmpty()) { Spacer(Modifier.height(10.dp)); Text(profile!!.favoriteThings.joinToString("  ·  "), Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodySmall) }
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!isSelf) Button(enabled = isSignedIn, onClick = onFollow, modifier = Modifier.weight(1f)) { Text(if (isFollowing) "Following" else "+ Follow") }
                        if (!isSelf && isSignedIn) OutlinedButton(onClick = onMessage, modifier = Modifier.weight(1f)) { IconText(Icons.Rounded.Mail, "Message") }
                        if (!isSelf && isSignedIn) {
                            var menuOpen by remember { mutableStateOf(false) }
                            Box {
                                TextButton(onClick = { menuOpen = true }, modifier = Modifier.semantics { contentDescription = "More options" }) {
                                    Text("⋯", fontWeight = FontWeight.Bold, modifier = Modifier.clearAndSetSemantics { })
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(text = { Text("⚑ Report chef", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onReport() })
                                    DropdownMenuItem(text = { Text(if (isBlocked) "Unblock chef" else "Block chef", color = MaterialTheme.colorScheme.error) }, onClick = { menuOpen = false; onToggleBlock() })
                                }
                            }
                        }
                    }
                    if (activeLive != null) Button(onClick = { onWatchLive(activeLive) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 14.dp)) { IconText(Icons.Rounded.Sensors, "Watch Live") }
                }
            }
        }
        item { Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Text("Finished dishes", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); Text("${recipes.size}") } }
        if (recipes.isEmpty()) item { EmptyState("No public recipes yet", "This chef has not published a finished dish yet.") }
        else items(recipes.chunked(2), key = { row -> row.joinToString("|") { it.id } }) { rowRecipes ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowRecipes.forEach { recipe ->
                    Card(Modifier.weight(1f).clickable { onOpenRecipe(recipe) }) {
                        Column {
                            val hero = recipe.media.firstOrNull { it.type == MediaType.IMAGE } ?: recipe.media.firstOrNull()
                            if (hero != null) RecipeMediaBanner(hero, Modifier.fillMaxWidth().height(150.dp)) else Box(Modifier.fillMaxWidth().height(150.dp).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) { Text("🍽️", style = MaterialTheme.typography.headlineLarge) }
                            Text(recipe.title, Modifier.padding(10.dp), fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                if (rowRecipes.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        item { Text("Follower identities are not exposed here. ChefVoice shows counts only for now.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun ProfileScreen(
    cloudConfigured: Boolean,
    isSignedIn: Boolean,
    signedInEmail: String,
    signedInEmailVerified: Boolean,
    moderatorAccess: Boolean,
    moderationReports: List<ChefReport>,
    moderationError: String,
    displayName: String,
    bio: String,
    photoUrl: String,
    coverPhotoUrl: String,
    favoriteThings: List<String>,
    recipeCount: Int,
    publicCount: Int,
    followerCount: Long,
    followingCount: Int,
    bookmarkCount: Int,
    bookmarks: List<Recipe>,
    accountBusy: Boolean,
    cloudMessage: String,
    needsReauthForDelete: Boolean,
    isPro: Boolean,
    proEntitlement: ProEntitlement,
    proPreviewAvailable: Boolean,
    proPreviewOverride: Boolean,
    onProPreviewChange: (Boolean) -> Unit,
    onSeePro: () -> Unit,
    secondPassUsed: Int,
    secondPassLimit: Int,
    cloudRecipeCount: Int,
    unreadMessageCount: Int,
    unreadNotificationCount: Int,
    appearance: Appearance,
    darkTheme: Boolean,
    onAppearanceChange: (Appearance) -> Unit,
    onSaveProfile: (String, String, List<String>) -> Unit,
    onUploadProfilePhoto: (String, Uri) -> Unit,
    onMessages: () -> Unit,
    onNotifications: () -> Unit,
    onCommunity: () -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    onVerifyEmail: () -> Unit,
    onDeleteAccount: () -> Unit,
    onConfirmDeletePassword: (String) -> Unit,
    onCancelDeleteReauth: () -> Unit,
    onModerateReport: (String, String, String, String) -> Unit,
    onSignOut: () -> Unit,
    onOpenRecipe: (Recipe) -> Unit,
    backup: BackupPanel = BackupPanel(),
    onBackupEnabledChange: (Boolean) -> Unit = {},
    onBackUpNow: () -> Unit = {},
    onRestore: () -> Unit = {},
    onCheckRestore: () -> Unit = {}
) {
    var name by remember(displayName) { mutableStateOf(displayName) }
    var bioText by remember(bio) { mutableStateOf(bio) }
    var favoritesText by remember(favoriteThings) { mutableStateOf(favoriteThings.joinToString(", ")) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var creatingAccount by remember { mutableStateOf(false) }
    var newChefName by remember { mutableStateOf("") }
    var editingProfile by remember { mutableStateOf(false) }
    var deleteArmed by remember { mutableStateOf(false) }
    var deletePassword by remember { mutableStateOf("") }
    var moderationNote by remember { mutableStateOf("") }
    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUploadProfilePhoto("avatar", uri)
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onUploadProfilePhoto("cover", uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Chef Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(if (isSignedIn) "Signed in as $signedInEmail" else "Your public cooking identity across ChefVoice Community.")
        }

        if (isSignedIn) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        RemoteProfileImage(coverPhotoUrl, "Chef profile cover", Modifier.fillMaxWidth().height(150.dp))
                        Row(Modifier.padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RemoteProfileImage(photoUrl, "Chef profile photo", Modifier.size(76.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(name.ifBlank { "Chef" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("$followerCount followers · $followingCount following · $publicCount public recipes", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        if (favoriteThings.isNotEmpty()) {
                            Text("Loves cooking " + favoriteThings.take(12).joinToString(", "), Modifier.padding(horizontal = 14.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                        if (editingProfile) {
                            Row(Modifier.padding(horizontal = 14.dp).padding(bottom = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    enabled = !accountBusy,
                                    onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Profile photo") }
                                OutlinedButton(
                                    enabled = !accountBusy,
                                    onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cover photo") }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { editingProfile = true },
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(bottom = 14.dp)
                            ) { IconText(Icons.Rounded.Edit, "Edit profile") }
                        }
                    }
                }
            }
        }

        // Profile editing needs an account to save to. These fields used to render
        // while signed out, above a Save button that could not do anything.
        if (isSignedIn && editingProfile) {
            item { OutlinedTextField(value = name, onValueChange = { name = it.take(80) }, label = { Text("Chef / display name") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
            item { OutlinedTextField(value = bioText, onValueChange = { bioText = it.take(500) }, label = { Text("Chef bio") }, supportingText = { Text("Tell people what you love about cooking.") }, modifier = Modifier.fillMaxWidth(), minLines = 3) }
            item {
                OutlinedTextField(
                    value = favoritesText,
                    onValueChange = { favoritesText = it.take(240) },
                    label = { Text("Favorite things to cook") },
                    supportingText = { Text("Comma separated · e.g. BBQ, pasta, seafood, baking") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
            item {
                Button(
                    enabled = !accountBusy,
                    onClick = {
                        onSaveProfile(name, bioText, favoritesText.split(',').map { it.trim() }.filter { it.isNotBlank() })
                        editingProfile = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Save Chef Profile") }
            }
        }

        if (!cloudConfigured) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Accounts are not available", fontWeight = FontWeight.Bold)
                        Text("Your recipes still work on this phone. This build was made without its Community connection.")
                    }
                }
            }
        } else if (!isSignedIn) {
            // Signing in and creating an account are separate modes. They used to share
            // one form, which showed returning users a "Chef name for new account" field
            // bound to the same state as the profile editor below - so typing a name
            // while signing in silently rewrote the saved display name.
            item {
                Text(
                    if (creatingAccount) "Create your ChefVoice account" else "Sign in to ChefVoice",
                    fontWeight = FontWeight.Bold
                )
            }
            item { OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
            item { OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation()) }
            if (creatingAccount) {
                item {
                    OutlinedTextField(
                        value = newChefName,
                        onValueChange = { newChefName = it.take(80) },
                        label = { Text("Chef name") },
                        supportingText = { Text("How other cooks will see you in Community. You can change it later.") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
            item {
                if (creatingAccount) {
                    Button(
                        enabled = !accountBusy && email.isNotBlank() && password.length >= 6 && newChefName.isNotBlank(),
                        onClick = { onSignUp(email, password, newChefName) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Create account") }
                } else {
                    Button(
                        enabled = !accountBusy && email.isNotBlank() && password.length >= 6,
                        onClick = { onSignIn(email, password) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Sign in") }
                }
            }
            item {
                OutlinedButton(
                    enabled = !accountBusy,
                    onClick = { creatingAccount = !creatingAccount },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (creatingAccount) "Already have an account? Sign in" else "New to ChefVoice? Create an account") }
            }
            if (!creatingAccount) {
                item { OutlinedButton(enabled = !accountBusy && email.isNotBlank(), onClick = { onResetPassword(email) }, modifier = Modifier.fillMaxWidth()) { Text("Forgot password?") } }
            }
        }

        if (isSignedIn) {
            item {
                ProMembershipCard(
                    isPro = isPro,
                    entitlement = proEntitlement,
                    secondPassUsed = secondPassUsed,
                    secondPassLimit = secondPassLimit,
                    cloudRecipeCount = cloudRecipeCount,
                    onSeePro = onSeePro
                )
            }
            item {
                PrivateBackupCard(
                    isPro = isPro,
                    emailVerified = signedInEmailVerified,
                    panel = backup,
                    onEnabledChange = onBackupEnabledChange,
                    onBackUpNow = onBackUpNow,
                    onRestore = onRestore,
                    onCheckRestore = onCheckRestore
                )
            }
            if (proPreviewAvailable) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Row(
                            Modifier.fillMaxWidth().toggleable(value = proPreviewOverride, role = Role.Switch, onValueChange = onProPreviewChange).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Preview ChefVoice Pro", fontWeight = FontWeight.Bold)
                                Text(
                                    "Debug builds only. Renders the Pro experience without a purchase. " +
                                        "Nothing is written to your account and this switch does not exist in a release build.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(checked = proPreviewOverride, onCheckedChange = null)
                        }
                    }
                }
            }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Community", fontWeight = FontWeight.Bold)
                    Text("$recipeCount saved recipes · $publicCount public · $bookmarkCount saved from Community")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onMessages, modifier = Modifier.weight(1f)) { IconText(Icons.Rounded.Mail, if (unreadMessageCount > 0) "Messages ($unreadMessageCount)" else "Messages", maxLines = 1) }
                        OutlinedButton(onClick = onNotifications, modifier = Modifier.weight(1f)) { IconText(Icons.Rounded.Notifications, if (unreadNotificationCount > 0) "Alerts ($unreadNotificationCount)" else "Alerts", maxLines = 1) }
                    }
                    OutlinedButton(onClick = onCommunity, modifier = Modifier.fillMaxWidth()) { IconText(Icons.Rounded.Public, "Find chefs") }
                }
            }
        }

        if (bookmarks.isNotEmpty()) {
            item { SectionTitle("Saved from Community") }
            items(bookmarks, key = { it.id }) { recipe -> RecipeCard(recipe) { onOpenRecipe(recipe) } }
        }

        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column {
                        Text("Appearance", fontWeight = FontWeight.Bold)
                        Text(
                            when (appearance) {
                                Appearance.SYSTEM -> if (darkTheme) "Blackout while your phone is in dark theme" else "Light while your phone is in light theme"
                                Appearance.LIGHT -> "Always light"
                                Appearance.BLACKOUT -> "Always Blackout: no bright white screens"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        Appearance.entries.forEachIndexed { index, option ->
                            SegmentedButton(
                                selected = appearance == option,
                                onClick = { onAppearanceChange(option) },
                                shape = SegmentedButtonDefaults.itemShape(index, Appearance.entries.size),
                                label = { Text(option.label, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        }

        if (isSignedIn) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Account & privacy", fontWeight = FontWeight.Bold)
                        Text("Email ${if (signedInEmailVerified) "verified" else "not verified"}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(enabled = !accountBusy && !signedInEmailVerified, onClick = onVerifyEmail, modifier = Modifier.weight(1f)) { Text(if (signedInEmailVerified) "Verified" else "Verify email") }
                            OutlinedButton(enabled = !accountBusy, onClick = { onResetPassword(signedInEmail) }, modifier = Modifier.weight(1f)) { Text("Reset password") }
                        }
                        Text("Deleting your cloud account removes your Community data and your private backup, but keeps the recipes saved on this phone.", style = MaterialTheme.typography.bodySmall)
                        Text("It does not cancel a Google Play subscription. If you pay for ChefVoice Pro, cancel it in Google Play too.", style = MaterialTheme.typography.bodySmall)
                        if (needsReauthForDelete) {
                            Text("For security, enter your password to confirm this is you before we permanently delete your account.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(
                                value = deletePassword,
                                onValueChange = { deletePassword = it },
                                label = { Text("Password") },
                                visualTransformation = PasswordVisualTransformation(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    enabled = !accountBusy && deletePassword.isNotBlank(),
                                    onClick = { onConfirmDeletePassword(deletePassword); deletePassword = "" },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Confirm delete") }
                                OutlinedButton(
                                    enabled = !accountBusy,
                                    onClick = { deletePassword = ""; deleteArmed = false; onCancelDeleteReauth() },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Cancel") }
                            }
                        } else if (!deleteArmed) {
                            OutlinedButton(enabled = !accountBusy, onClick = { deleteArmed = true }, modifier = Modifier.fillMaxWidth()) { Text("Delete ChefVoice cloud account") }
                        } else {
                            Text("Confirm permanent cloud deletion. Recent sign-in is required.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !accountBusy, onClick = { deleteArmed = false; onDeleteAccount() }, modifier = Modifier.weight(1f)) { Text("Confirm delete") }
                                OutlinedButton(onClick = { deleteArmed = false }, modifier = Modifier.weight(1f)) { Text("Cancel") }
                            }
                        }
                    }
                }
            }
        }

        if (moderatorAccess) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Safety moderation", fontWeight = FontWeight.Bold)
                        Text("Visible only to ChefVoice admin/moderator claims.", style = MaterialTheme.typography.bodySmall)
                        if (moderationError.isNotBlank()) Text(moderationError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(value = moderationNote, onValueChange = { moderationNote = it.take(1000) }, label = { Text("Optional moderator note") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                }
            }
            if (moderationReports.isEmpty()) item { Text("No recent reports.", style = MaterialTheme.typography.bodySmall) }
            items(moderationReports, key = { "report-${it.id}" }) { report ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${report.targetType}: ${report.targetId.ifBlank { report.targetUid }}", fontWeight = FontWeight.Bold)
                        Text(report.reason)
                        Text("Status: ${report.status}", style = MaterialTheme.typography.bodySmall)
                        if (report.status == "open") {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(enabled = !accountBusy, onClick = { onModerateReport(report.id, "reviewed", moderationNote, "") }, modifier = Modifier.weight(1f)) { Text("Reviewed") }
                                run {
                                    val action = when (report.targetType.lowercase()) {
                                        "user" -> "restrict_24h"
                                        "recipe" -> "unpublish_recipe"
                                        "comment", "reply", "message" -> "remove_content"
                                        else -> ""
                                    }
                                    val label = when (action) {
                                        "restrict_24h" -> "Restrict 24h"
                                        "unpublish_recipe" -> "Remove from Community"
                                        "remove_content" -> "Remove content"
                                        else -> "Action unavailable"
                                    }
                                    Button(enabled = !accountBusy && action.isNotBlank(), onClick = { onModerateReport(report.id, "actioned", moderationNote, action) }, modifier = Modifier.weight(1f)) { Text(label) }
                                }
                            }
                            OutlinedButton(enabled = !accountBusy, onClick = { onModerateReport(report.id, "dismissed", moderationNote, "") }, modifier = Modifier.fillMaxWidth()) { Text("Dismiss") }
                        } else if (report.moderatorNote.isNotBlank() || report.action.isNotBlank()) {
                            Text(report.moderatorNote.ifBlank { report.action }, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        if (cloudMessage.isNotBlank()) item { Text(cloudMessage, style = MaterialTheme.typography.bodySmall) }
        if (isSignedIn) item { OutlinedButton(onClick = onSignOut, modifier = Modifier.fillMaxWidth()) { Text("Sign out") } }
        item {
            // Play requires the privacy policy to be reachable inside the app, signed in or
            // not, as well as from the listing. This used to be a stale "v0.10.1 adds..."
            // release note.
            val uriHandler = LocalUriHandler.current
            val context = LocalContext.current
            val version = remember {
                runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = { runCatching { uriHandler.openUri(PRIVACY_POLICY_URL) } }) { Text("Privacy policy") }
                if (version.isNotBlank()) Text("ChefVoice $version", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

private const val PRIVACY_POLICY_URL = "https://chefvoice-d7fec-legal.web.app/privacy.html"

@Composable
private fun ChefProfileSummaryCard(profile: ChefProfile) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RemoteProfileImage(profile.photoUrl, "${profile.displayName} profile photo", Modifier.size(56.dp))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.displayName.ifBlank { "Chef" }, fontWeight = FontWeight.Bold)
                    if (profile.bio.isNotBlank()) Text(profile.bio, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                }
            }
            if (profile.favoriteThings.isNotEmpty()) FavoriteThingsCard(profile.favoriteThings)
        }
    }
}

@Composable
private fun FavoriteThingsCard(items: List<String>) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Favorite things to cook", fontWeight = FontWeight.Bold)
            Text(items.take(12).joinToString("  ·  "))
        }
    }
}

@Composable
private fun RemoteProfileImage(url: String, description: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        ChefAsyncImage(
            model = url.takeIf { it.startsWith("https://") },
            contentDescription = description,
            modifier = Modifier.fillMaxSize()
        ) {
            Icon(Icons.Rounded.Person, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Holds the screen awake while the chef is capturing. A phone propped against the
 * flour bag should not lock itself halfway through a recipe.
 */
@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun BrandCoverScreen() {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.chefvoice_cover),
            contentDescription = "ChefVoice cover",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun BrandHeroImage(resId: Int, contentDescription: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp)
    ) {
        Image(
            painter = painterResource(resId),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(170.dp)
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun EmptyState(title: String, body: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(body)
        }
    }
}

/**
 * Placeholder pricing for the pre-billing demo only.
 *
 * Real prices must come from Play `ProductDetails.formattedPrice` once Billing is
 * wired: Play localises price and currency per storefront, and a hard-coded string
 * shows the wrong currency to most of the world. This object exists so there is
 * exactly one place to delete when that lands.
 */
private object DemoPricing {
    const val ANNUAL_NOTE = "Save about 52% versus monthly"
}

/**
 * Remaining complimentary access in whatever unit reads naturally. "641 days left" is
 * true and useless; a chef two years into free Pro wants to hear months. Only used for
 * the founding window — the 90-day promo stays in days, where the precision is the
 * point and "2 months left" would blur a deadline that is close enough to matter.
 */
private fun remainingLabel(days: Int): String =
    if (days >= 60) {
        val months = days / 30
        "$months month${if (months == 1) "" else "s"}"
    } else {
        "$days day${if (days == 1) "" else "s"}"
    }

@Composable
private fun ProMembershipCard(
    isPro: Boolean,
    entitlement: ProEntitlement,
    secondPassUsed: Int,
    secondPassLimit: Int,
    cloudRecipeCount: Int,
    onSeePro: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when {
                        isPro && entitlement.isFounding -> "ChefVoice Pro · Founding member"
                        isPro && entitlement.isPromo -> "ChefVoice Pro · Free launch access"
                        isPro -> "ChefVoice Pro"
                        else -> "ChefVoice Free"
                    },
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (isPro) Text("Active", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }

            when {
                // Complimentary access is stated plainly, before any payment-state
                // messaging below. These chefs never entered a payment method, so
                // warning them about one, or offering to manage a subscription they
                // do not have, would be nonsense.
                isPro && entitlement.isFounding -> {
                    val days = entitlement.daysRemaining()
                    Text(
                        when {
                            days <= 0 ->
                                "Your founding Pro access has ended. Everything you cooked stays yours."
                            // Defensive: a founding grant always carries an expiry now.
                            days == Int.MAX_VALUE ->
                                "You were one of the first ${FoundingAccess.SEATS} chefs on " +
                                    "ChefVoice. Pro is yours — no card, no renewal, nothing to cancel."
                            else ->
                                "You were one of the first ${FoundingAccess.SEATS} chefs on " +
                                    "ChefVoice. Pro is free for ${FoundingAccess.FOUNDING_YEARS} " +
                                    "years — ${remainingLabel(days)} left. No card, no renewal, " +
                                    "nothing to cancel."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                isPro && entitlement.isPromo -> {
                    val days = entitlement.daysRemaining()
                    Text(
                        if (days > 0)
                            "The first ${FoundingAccess.PROMO_DAYS} days of Pro are free — " +
                                "$days ${if (days == 1) "day" else "days"} left. " +
                                "No card, and nothing happens automatically when it ends."
                        else "Your free Pro access has ended. Everything you cooked stays yours.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                // Grace period and account hold are the states worth surfacing plainly.
                // A large share of subscription churn is a failed card, not a decision,
                // and a chef who does not know their payment failed cannot fix it.
                entitlement.status == ProEntitlement.STATUS_IN_GRACE -> Text(
                    "Your last payment did not go through. Google Play is retrying — update your payment method to keep Pro.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                entitlement.status == ProEntitlement.STATUS_ON_HOLD -> Text(
                    "Your subscription is on hold because payment failed. Pro features are paused until it is fixed in Google Play.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                entitlement.status == ProEntitlement.STATUS_PAUSED -> Text(
                    "Your subscription is paused. Resume it in Google Play to get Pro back.",
                    style = MaterialTheme.typography.bodySmall
                )
                isPro && entitlement.isLifetime -> Text(
                    "You bought ChefVoice Pro for life — nothing to renew, ever.",
                    style = MaterialTheme.typography.bodySmall
                )
                isPro -> Text(
                    "Unlimited cloud recipes, private backup, video, and ${ProTierLimits.SECOND_PASS_PER_MONTH} Second Pass reviews a month.",
                    style = MaterialTheme.typography.bodySmall
                )
                else -> Text(
                    "${FreeTierLimits.CLOUD_RECIPES} cloud recipes, 1 photo per recipe, and " +
                        "${FreeTierLimits.SECOND_PASS_PER_MONTH} Second Pass reviews a month. " +
                        "Cooking and local recipes are always free.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            HorizontalDivider()
            Text(
                "Second Pass this month: $secondPassUsed of $secondPassLimit",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                if (isPro) "Cloud-synced recipes: $cloudRecipeCount"
                else "Cloud-synced recipes: $cloudRecipeCount of ${FreeTierLimits.CLOUD_RECIPES}",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                if (isPro) "Video slots unlocked" else "Video slots need Pro · 1 photo per recipe on Free",
                style = MaterialTheme.typography.bodySmall
            )

            if (!isPro) {
                Button(onClick = onSeePro, modifier = Modifier.fillMaxWidth()) { Text("See ChefVoice Pro") }
            }
        }
    }
}

/** What Profile shows of private backup and restore (audit F11). */
internal data class BackupPanel(
    val enabled: Boolean = false,
    val running: Boolean = false,
    val pendingCount: Int = 0,
    val status: String = "",
    val restoreChecked: Boolean = false,
    val restorableCount: Int = 0,
    val restoreRunning: Boolean = false,
    val restoreStatus: String = ""
)

/**
 * Private backup of recipes and original cooking audio (audit F11): part of Pro, and off until
 * the chef turns it on. Restoring what the account holds is for every signed-in chef.
 */
@Composable
internal fun PrivateBackupCard(
    isPro: Boolean,
    emailVerified: Boolean,
    panel: BackupPanel,
    onEnabledChange: (Boolean) -> Unit,
    onBackUpNow: () -> Unit,
    onRestore: () -> Unit,
    onCheckRestore: () -> Unit
) {
    val on = panel.enabled && isPro
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                Modifier.fillMaxWidth().toggleable(value = on, role = Role.Switch, onValueChange = onEnabledChange),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Private backup", fontWeight = FontWeight.Bold)
                    Text(
                        "Keeps a private copy of your recipes, their photos and videos, and your original cooking audio " +
                            "in your ChefVoice account, so a lost or replaced phone loses nothing. Only you can see it.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(checked = on, onCheckedChange = null)
            }
            when {
                !isPro -> Text(
                    "Part of ChefVoice Pro. Anything already in your account stays there, and you can restore it any time.",
                    style = MaterialTheme.typography.bodySmall
                )
                !on -> Text("Off. Recipes you publish are in your account either way.", style = MaterialTheme.typography.bodySmall)
                !emailVerified -> Text(
                    "Verify your email to start backing up. Your recipes stay saved on this phone.",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
                else -> {
                    Text(
                        when {
                            panel.running -> "Backing up…"
                            panel.pendingCount == 1 -> "1 recipe waiting to back up."
                            panel.pendingCount > 1 -> "${panel.pendingCount} recipes waiting to back up."
                            else -> "Everything on this phone is backed up."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    if (panel.status.isNotBlank()) Text(panel.status, style = MaterialTheme.typography.bodySmall)
                    if (panel.pendingCount > 0) {
                        OutlinedButton(enabled = !panel.running, onClick = onBackUpNow, modifier = Modifier.fillMaxWidth()) { Text("Back up now") }
                    }
                }
            }
            HorizontalDivider()
            Text("Restore", fontWeight = FontWeight.Bold)
            Text(
                when {
                    panel.restoreRunning -> panel.restoreStatus.ifBlank { "Restoring…" }
                    panel.restorableCount == 1 -> "1 recipe in your account isn't on this phone."
                    panel.restorableCount > 1 -> "${panel.restorableCount} recipes in your account aren't on this phone."
                    panel.restoreStatus.isNotBlank() -> panel.restoreStatus
                    !panel.restoreChecked -> "Checking your account…"
                    else -> "Every recipe in your account is on this phone."
                },
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
            if (!panel.restoreRunning && panel.restorableCount > 0) {
                if (panel.restoreStatus.isNotBlank()) Text(panel.restoreStatus, style = MaterialTheme.typography.bodySmall)
                Text("Their original cooking audio comes back too, which can be large. Wi-Fi is best.", style = MaterialTheme.typography.bodySmall)
                Button(onClick = onRestore, modifier = Modifier.fillMaxWidth()) { Text("Restore to this phone") }
            } else if (!panel.restoreRunning && panel.restoreChecked) {
                TextButton(onClick = onCheckRestore) { Text("Check my account again") }
            }
        }
    }
}

/**
 * The Library's offer of the account's recipes this phone does not have: after a new phone, a
 * reset, or a recipe backed up or published somewhere else (audit F11).
 */
@Composable
internal fun RestoreOfferCard(
    count: Int,
    running: Boolean,
    status: String,
    onRestore: () -> Unit,
    onDismiss: () -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("In your ChefVoice account", fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
            if (running) {
                Text(
                    status.ifBlank { "Restoring…" },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            } else {
                Text(
                    (if (count == 1) "1 recipe in your account isn't on this phone." else "$count recipes in your account aren't on this phone.") +
                        " Restoring brings back their original cooking audio too; Wi-Fi is best.",
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onRestore, modifier = Modifier.weight(1f)) { Text("Restore") }
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Not now") }
                }
            }
        }
    }
}

/**
 * The paywall. Worded as capability rather than restriction, and never shown before
 * a chef has finished a recipe — the value has to land before the ask.
 */
@Composable
private fun ProPaywallDialog(
    trigger: String,
    monthlyPrice: String,
    annualPrice: String,
    lifetimePrice: String,
    onDismiss: () -> Unit,
    onStartCheckout: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ChefVoice Pro") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    when (trigger) {
                        PaywallTrigger.SECOND_PASS ->
                            "Second Pass checks every recipe against your original audio and shows you what it caught. " +
                                "Two free each month — ${ProTierLimits.SECOND_PASS_PER_MONTH} a month with ChefVoice Pro."
                        PaywallTrigger.CLOUD_LIMIT ->
                            "You've filled your ${FreeTierLimits.CLOUD_RECIPES} free cloud recipes. " +
                                "ChefVoice Pro syncs your whole cookbook so it survives a lost phone."
                        PaywallTrigger.VIDEO ->
                            "Video slots let you show the technique, not just the result. ChefVoice Pro unlocks them."
                        PaywallTrigger.BACKUP ->
                            "Private backup keeps every recipe you cook, and the recording of you cooking it, in your " +
                                "ChefVoice account. A lost or replaced phone loses nothing. It's part of ChefVoice Pro."
                        else ->
                            "More room to cook, sync and review — without touching what's already free."
                    }
                )
                Text("Pro includes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                Text(
                    "• Unlimited cloud-synced recipes\n" +
                        "• Private backup of your recipes and original cooking audio\n" +
                        "• Video slots on your recipes\n" +
                        "• ${ProTierLimits.SECOND_PASS_PER_MONTH} Second Pass reviews a month\n" +
                        "• Private recipes, collections, export and print",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    "Cooking, the deterministic parser and every recipe saved on this phone stay free and keep working.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(
                    onClick = { onStartCheckout(ProEntitlement.PRODUCT_ANNUAL) },
                    enabled = annualPrice.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(annualPrice.ifBlank { "Annual — loading price…" } + "/year") }
                Text(DemoPricing.ANNUAL_NOTE, style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    onClick = { onStartCheckout(ProEntitlement.PRODUCT_MONTHLY) },
                    enabled = monthlyPrice.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(monthlyPrice.ifBlank { "Monthly — loading price…" } + "/month") }
                OutlinedButton(
                    onClick = { onStartCheckout(ProEntitlement.PRODUCT_LIFETIME) },
                    enabled = lifetimePrice.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) { Text((lifetimePrice.ifBlank { "Lifetime — loading price…" }) + " once, forever") }
                TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text("Not now") }
            }
        }
    )
}

/** Where a paywall was raised from. Recorded with the `paywall_shown` analytics event. */
object PaywallTrigger {
    const val SECOND_PASS = "second_pass"
    const val CLOUD_LIMIT = "cloud_limit"
    const val VIDEO = "video"
    const val PROFILE = "profile"
    const val BACKUP = "backup"
}
