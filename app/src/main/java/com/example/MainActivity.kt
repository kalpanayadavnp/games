package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.SafariAudioEngine
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.SafariDatabase
import com.example.data.SafariRepository
import com.example.notifications.SafariNotificationHelper
import com.example.ui.components.InteractiveDoodlePadScreen
import com.example.ui.screens.GameArenaScreen
import com.example.ui.screens.ProfileManagerScreen
import com.example.ui.screens.ReminderSettingsDialog
import com.example.ui.screens.SafariHubScreen
import com.example.ui.screens.StickerAlbumScreen
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.SafariSproutsTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.GameSessionViewModel
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private lateinit var audioEngine: SafariAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        SafariNotificationHelper.ensureChannel(applicationContext)
        val db = SafariDatabase.getInstance(applicationContext)
        val repository = SafariRepository(db.safariDao(), applicationContext)
        audioEngine = SafariAudioEngine(
            context = applicationContext,
            initialMuted = repository.isMutedInitially,
            initialLanguage = repository.appLanguage.value
        )

        setContent {
            SafariSproutsTheme {
                SafariSproutsApp(
                    repository = repository,
                    audioEngine = audioEngine
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::audioEngine.isInitialized) {
            audioEngine.shutdown()
        }
    }
}

@Composable
fun SafariSproutsApp(
    repository: SafariRepository,
    audioEngine: SafariAudioEngine
) {
    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(repository, audioEngine)
    )
    val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()

    val gameViewModel = remember(repository, audioEngine) {
        GameSessionViewModel(repository, audioEngine)
    }
    val gameState by gameViewModel.state.collectAsStateWithLifecycle()
    var showReminderDialog by remember { mutableStateOf(false) }

    if (!uiState.isLoaded) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = JungleEmerald)
        }
        return
    }

    val dest = uiState.destination
    val lang = uiState.language
    val showBottomBar = dest !is AppDestination.PlayingGame

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = JungleBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = JungleSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets.navigationBars
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = com.example.ui.theme.KidInkBlack,
                        selectedTextColor = com.example.ui.theme.KidInkBlack,
                        indicatorColor = com.example.ui.theme.SafariLime,
                        unselectedIconColor = ForestMutedInk,
                        unselectedTextColor = ForestMutedInk
                    )
                    NavigationBarItem(
                        selected = dest is AppDestination.Hub,
                        onClick = { mainViewModel.navigateToHub() },
                        icon = {
                            Icon(
                                imageVector = if (dest is AppDestination.Hub) Icons.Rounded.Explore else Icons.Outlined.Explore,
                                contentDescription = AppStrings.navGames(lang)
                            )
                        },
                        label = {
                            Text(
                                text = AppStrings.navGames(lang),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_games")
                    )

                    NavigationBarItem(
                        selected = dest is AppDestination.DoodlePad,
                        onClick = { mainViewModel.openDoodlePad() },
                        icon = {
                            Icon(
                                imageVector = if (dest is AppDestination.DoodlePad) Icons.Rounded.Brush else Icons.Outlined.Brush,
                                contentDescription = "Doodle Pad"
                            )
                        },
                        label = {
                            Text(
                                text = if (lang == AppLanguage.NEPALI) "चित्र" else "Doodle",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_doodle")
                    )

                    NavigationBarItem(
                        selected = dest is AppDestination.StickerAlbum,
                        onClick = { mainViewModel.openStickerAlbum() },
                        icon = {
                            Icon(
                                imageVector = if (dest is AppDestination.StickerAlbum) Icons.Rounded.CollectionsBookmark else Icons.Outlined.CollectionsBookmark,
                                contentDescription = AppStrings.navStickers(lang)
                            )
                        },
                        label = {
                            Text(
                                text = AppStrings.navStickers(lang),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_stickers")
                    )

                    NavigationBarItem(
                        selected = dest is AppDestination.ProfileManager,
                        onClick = { mainViewModel.openProfileManager() },
                        icon = {
                            Icon(
                                imageVector = if (dest is AppDestination.ProfileManager) Icons.Rounded.Groups else Icons.Outlined.Groups,
                                contentDescription = AppStrings.navExplorers(lang)
                            )
                        },
                        label = {
                            Text(
                                text = AppStrings.navExplorers(lang),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_explorers")
                    )
                }
            }
        }
    ) { innerPadding ->
        when (dest) {
            AppDestination.Hub -> {
                SafariHubScreen(
                    uiState = uiState,
                    onSelectFilter = mainViewModel::selectFilter,
                    onSelectGrade = mainViewModel::setGradeLevel,
                    onToggleLanguage = mainViewModel::toggleLanguage,
                    onToggleMute = mainViewModel::toggleMute,
                    onSpeakGreeting = mainViewModel::speakGreeting,
                    onOpenGame = mainViewModel::openGame,
                    onOpenProfileManager = mainViewModel::openProfileManager,
                    onOpenReminders = { showReminderDialog = true },
                    onOpenDoodlePad = mainViewModel::openDoodlePad,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestination.DoodlePad -> {
                InteractiveDoodlePadScreen(
                    explorerName = uiState.activeProfile?.name ?: "Aarav Yadav",
                    language = lang,
                    onBack = mainViewModel::navigateToHub,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestination.StickerAlbum -> {
                StickerAlbumScreen(
                    uiState = uiState,
                    onBackToHub = mainViewModel::navigateToHub,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestination.ProfileManager -> {
                ProfileManagerScreen(
                    uiState = uiState,
                    onSwitchProfile = mainViewModel::switchProfile,
                    onCreateProfile = mainViewModel::createProfile,
                    onDeleteProfile = mainViewModel::deleteProfile,
                    onBackToHub = mainViewModel::navigateToHub,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            is AppDestination.PlayingGame -> {
                val activeProfile = uiState.activeProfile
                val activeBuddy = AnimalBuddy.fromKey(activeProfile?.buddyKey ?: AnimalBuddy.AARAV.key)
                val activeGrade = uiState.activeGrade

                LaunchedEffect(dest.gameId, activeProfile?.id, activeGrade, lang) {
                    gameViewModel.startSession(
                        gameId = dest.gameId,
                        gradeLevel = activeGrade,
                        language = lang,
                        profileId = activeProfile?.id ?: -1L,
                        explorerName = activeProfile?.name ?: "Aarav Yadav",
                        buddy = activeBuddy
                    )
                }

                GameArenaScreen(
                    state = gameState,
                    isMuted = uiState.isMuted,
                    onToggleMute = mainViewModel::toggleMute,
                    onToggleLanguage = mainViewModel::toggleLanguage,
                    onRepeatPrompt = gameViewModel::repeatPrompt,
                    onTapMangoCount = gameViewModel::toggleCountedMango,
                    onTapMultiplyBasket = gameViewModel::tapMultiplyBasket,
                    onSelectSingleChoice = gameViewModel::submitSingleChoice,
                    onTapTileChoice = gameViewModel::tapTileChoice,
                    onRemoveLastTile = gameViewModel::removeLastBuiltTile,
                    onClearTiles = gameViewModel::clearBuiltTiles,
                    onPlayAgain = {
                        gameViewModel.startSession(
                            gameId = dest.gameId,
                            gradeLevel = activeGrade,
                            language = lang,
                            profileId = activeProfile?.id ?: -1L,
                            explorerName = activeProfile?.name ?: "Aarav Yadav",
                            buddy = activeBuddy
                        )
                    },
                    onExitGame = mainViewModel::navigateToHub,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }

    if (showReminderDialog) {
        ReminderSettingsDialog(
            language = lang,
            onDismiss = { showReminderDialog = false }
        )
    }
}
