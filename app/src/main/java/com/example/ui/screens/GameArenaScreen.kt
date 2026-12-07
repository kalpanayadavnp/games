package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.curriculum.AppStrings
import com.example.curriculum.SafariQuestion
import com.example.ui.components.AnimatedJungleSkyOverlay
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.ConfettiStarBurst
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.ListenPromptPill
import com.example.ui.components.SoundToggleButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.StorybookDoodleOverlay
import com.example.ui.components.TactileSafariButton
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleBackgroundBottom
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.MangoSunshineContainer
import com.example.ui.theme.OnMangoSunshineContainer
import com.example.viewmodel.GameSessionState

@Composable
fun GameArenaScreen(
    state: GameSessionState,
    isMuted: Boolean,
    onToggleMute: () -> Unit,
    onToggleLanguage: () -> Unit,
    onRepeatPrompt: () -> Unit,
    onTapMangoCount: () -> Unit,
    onTapMultiplyBasket: (Int) -> Unit,
    onSelectSingleChoice: (String) -> Unit,
    onTapTileChoice: (Int) -> Unit,
    onRemoveLastTile: () -> Unit,
    onClearTiles: () -> Unit,
    onPlayAgain: () -> Unit,
    onExitGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onExitGame)
    val lang = state.language

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        com.example.ui.theme.SafariLimeSoft.copy(alpha = 0.52f),
                        com.example.ui.theme.SafariCanvasMint,
                        JungleBackgroundBottom
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        StorybookDoodleOverlay()
        AnimatedJungleSkyOverlay()

        if (state.isCompleted) {
            RoundCelebrationView(
                state = state,
                onPlayAgain = onPlayAgain,
                onExitGame = onExitGame,
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize()
            )
            ConfettiStarBurst(triggerKey = "round_complete_${state.gameId}")
        } else {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        modifier = Modifier
                            .size(46.dp)
                            .testTag("game_back_button"),
                        shape = CircleShape,
                        color = JungleSurface,
                        border = BorderStroke(1.5.dp, JungleSandBorder)
                    ) {
                        IconButton(onClick = onExitGame) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Safari Hub",
                                tint = ForestInk
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = AppStrings.gameTitle(state.gameId, lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${AppStrings.gradeLabel(state.gradeLevel, lang)} • ${AppStrings.questionProgress(state.currentIndex + 1, state.totalQuestions, lang)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestMutedInk
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LanguageTogglePill(language = lang, onToggle = onToggleLanguage)
                        SoundToggleButton(isMuted = isMuted, onToggle = onToggleMute)
                    }
                }

                val progress = if (state.totalQuestions > 0) {
                    (state.currentIndex + if (state.isQuestionSolved) 1 else 0).toFloat() / state.totalQuestions
                } else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(50)),
                    color = JungleEmerald,
                    trackColor = JungleSandBorder.copy(alpha = 0.45f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BuddyAvatar(
                            buddy = state.buddy,
                            size = 42.dp,
                            animateBob = state.isQuestionSolved
                        )
                        Text(
                            text = if (state.isQuestionSolved) state.feedbackMessage else state.buddy.localizedName(lang),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.isQuestionSolved) JungleEmerald else ForestInk
                        )
                    }

                    ListenPromptPill(
                        label = AppStrings.listenButton(lang),
                        onClick = onRepeatPrompt
                    )
                }

                AnimatedVisibility(visible = state.showHint && !state.isQuestionSolved) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MangoSunshineContainer,
                        border = BorderStroke(1.5.dp, MangoSunshine)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = OnMangoSunshineContainer
                            )
                            Text(
                                text = state.feedbackMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnMangoSunshineContainer
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = state.currentIndex to state.currentQuestion,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "questionTransition"
                ) { (_, question) ->
                    when (question) {
                        is SafariQuestion.MangoMath -> MangoMathBoard(
                            question = question,
                            state = state,
                            onSelectAnswer = onSelectSingleChoice,
                            onTapMangoCount = onTapMangoCount
                        )
                        is SafariQuestion.MultiplySafari -> MultiplySafariBoard(
                            question = question,
                            state = state,
                            onSelectAnswer = onSelectSingleChoice,
                            onTapBasket = onTapMultiplyBasket
                        )
                        is SafariQuestion.RiverHop -> RiverHopBoard(
                            question = question,
                            state = state,
                            onSelectAnswer = onSelectSingleChoice
                        )
                        is SafariQuestion.ParrotPhonics -> ParrotPhonicsBoard(
                            question = question,
                            state = state,
                            onTapTile = onTapTileChoice,
                            onRemoveLast = onRemoveLastTile,
                            onClear = onClearTiles
                        )
                        is SafariQuestion.SentenceBuilder,
                        is SafariQuestion.SightWordCatch -> MonkeyVineBoard(
                            question = question,
                            state = state,
                            onTapTile = onTapTileChoice,
                            onRemoveLast = onRemoveLastTile,
                            onClear = onClearTiles,
                            onSelectSightWord = onSelectSingleChoice
                        )
                        null -> Unit
                    }
                }
            }

            if (state.isQuestionSolved) {
                ConfettiStarBurst(triggerKey = state.currentIndex)
            }
        }
    }
}

@Composable
private fun RoundCelebrationView(
    state: GameSessionState,
    onPlayAgain: () -> Unit,
    onExitGame: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = state.language
    val outcome = state.saveOutcome
    val starsEarned = outcome?.starsEarned ?: 3
    val newStickers = outcome?.newlyUnlockedStickers.orEmpty()

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        BuddyAvatar(
            buddy = state.buddy,
            size = 108.dp,
            borderColor = MangoSunshine,
            animateBob = true
        )

        Text(
            text = AppStrings.celebrationTitle(state.explorerName, lang),
            style = MaterialTheme.typography.headlineMedium,
            color = ForestInk,
            textAlign = TextAlign.Center
        )

        StarRatingRow(earnedStars = starsEarned, starSize = 48.dp)

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = JungleSurface,
            border = BorderStroke(2.dp, JungleSandBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MangoSunshine
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = AppStrings.starsEarnedText(starsEarned, lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = ForestInk
                    )
                }
                Text(
                    text = AppStrings.accuracyText(state.firstTryCorrectCount, state.totalQuestions, lang),
                    style = MaterialTheme.typography.bodyLarge,
                    color = ForestMutedInk,
                    textAlign = TextAlign.Center
                )
            }
        }

        if (newStickers.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = JungleEmeraldContainer,
                border = BorderStroke(2.dp, JungleEmerald)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = AppStrings.newStickerUnlocked(lang),
                        style = MaterialTheme.typography.titleLarge,
                        color = JungleEmerald
                    )
                    newStickers.forEach { sticker ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = sticker.icon,
                                    contentDescription = null,
                                    tint = sticker.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = sticker.localizedTitle(lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForestInk
                                )
                                Text(
                                    text = sticker.localizedHint(lang),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ForestMutedInk
                                )
                            }
                        }
                    }
                }
            }
        }

        TactileSafariButton(
            text = AppStrings.playAgain(lang),
            onClick = onPlayAgain,
            containerColor = JungleEmerald,
            testTag = "play_again_button",
            leadingContent = {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = Color.White
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        TactileSafariButton(
            text = AppStrings.backToSafari(lang),
            onClick = onExitGame,
            containerColor = MangoSunshine,
            testTag = "back_to_safari_button",
            modifier = Modifier.fillMaxWidth()
        )
    }
}
