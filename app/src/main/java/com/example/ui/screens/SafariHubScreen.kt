package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.GameId
import com.example.data.GameProgress
import com.example.data.GradeLevel
import com.example.data.StickerCatalog
import com.example.data.SubjectArea
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.CartoonFrogHopMascot
import com.example.ui.components.CartoonMangoMascot
import com.example.ui.components.CartoonMonkeyMascot
import com.example.ui.components.CartoonParrotMascot
import com.example.ui.components.CartoonTigerMultiplyMascot
import com.example.ui.components.GradeTogglePill
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.NotificationBellButton
import com.example.ui.components.SoundToggleButton
import com.example.ui.components.StarRatingRow
import com.example.ui.components.StorybookDoodleOverlay
import com.example.ui.components.TactileSafariButton
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.HeroCoralContainer
import com.example.ui.theme.HeroCoralOrange
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.KidInkBlack
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealContainer
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.MangoSunshineContainer
import com.example.ui.theme.SafariCanvasMint
import com.example.ui.theme.SafariLime
import com.example.ui.theme.SafariLimeSoft
import com.example.ui.theme.ToucanCoral
import com.example.ui.theme.ToucanCoralContainer
import com.example.ui.theme.VinePurple
import com.example.ui.theme.VinePurpleContainer
import com.example.viewmodel.MainUiState
import com.example.viewmodel.SubjectFilter

@Composable
fun SafariHubScreen(
    uiState: MainUiState,
    onSelectFilter: (SubjectFilter) -> Unit,
    onSelectGrade: (GradeLevel) -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleMute: () -> Unit,
    onSpeakGreeting: () -> Unit,
    onOpenGame: (GameId) -> Unit,
    onOpenProfileManager: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenDoodlePad: () -> Unit,
    modifier: Modifier = Modifier
) {
    val profile = uiState.activeProfile
    val buddy = AnimalBuddy.fromKey(profile?.buddyKey ?: AnimalBuddy.AARAV.key)
    val grade = uiState.activeGrade
    val lang = uiState.language
    val explorerName = profile?.name ?: "Aarav Yadav"

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0.0f to SafariLime,
                    0.34f to SafariLimeSoft,
                    0.56f to SafariCanvasMint,
                    1.0f to SafariCanvasMint
                )
            )
    ) {
        val columns = if (maxWidth >= 680.dp) 3 else 2
        val games = uiState.filteredGames

        StorybookDoodleOverlay()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean, airy top bar with circular white buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("profile_pill_button"),
                            shape = CircleShape,
                            color = JungleSurface,
                            shadowElevation = 2.dp
                        ) {
                            IconButton(onClick = onOpenProfileManager) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = AppStrings.switchExplorer(lang),
                                    tint = KidInkBlack
                                )
                            }
                        }

                        LanguageTogglePill(language = lang, onToggle = onToggleLanguage)
                    }

                    Text(
                        text = "SafariSprouts",
                        style = MaterialTheme.typography.titleLarge,
                        color = KidInkBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        NotificationBellButton(onClick = onOpenReminders)
                        SoundToggleButton(isMuted = uiState.isMuted, onToggle = onToggleMute)
                    }
                }
            }

            // 2. Bold Kid-Friendly Hero Header (Big Coral Name + Quest Level + Animated Aarav Cartoon)
            item {
                KidHeroHeader(
                    explorerName = explorerName,
                    buddy = buddy,
                    grade = grade,
                    language = lang,
                    onSpeakGreeting = onSpeakGreeting,
                    onQuickPlay = {
                        val nextGame = games.firstOrNull { it == GameId.MULTIPLY_SAFARI }
                            ?: games.firstOrNull()
                            ?: GameId.MANGO_MATH
                        onOpenGame(nextGame)
                    }
                )
            }

            // 3. Signature White Floating 3-Stat Capsule Bar (Quest | Stars | Stickers)
            item {
                FloatingKidStatsBar(
                    grade = grade,
                    language = lang,
                    totalStars = profile?.totalStars ?: 0,
                    unlockedStickers = uiState.unlockedStickers.size,
                    totalStickers = StickerCatalog.all.size,
                    onTapStars = onSpeakGreeting
                )
            }

            // 4. Chunky Pill Selectors (Black Active / White Inactive)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            GradeTogglePill(
                                selectedGrade = grade,
                                language = lang,
                                onSelectGrade = onSelectGrade
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(SubjectFilter.entries) { filter ->
                            val selected = uiState.selectedFilter == filter
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .minimumInteractiveComponentSize()
                                    .clickable { onSelectFilter(filter) }
                                    .testTag("filter_${filter.name.lowercase()}"),
                                shape = RoundedCornerShape(50),
                                color = if (selected) KidInkBlack else JungleSurface,
                                shadowElevation = if (selected) 3.dp else 1.5.dp
                            ) {
                                Text(
                                    text = AppStrings.filterLabel(filter, lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.White else KidInkBlack,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                    maxLines = 1
                                )
                            }
                        }

                        item {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .minimumInteractiveComponentSize()
                                    .clickable(onClick = onOpenDoodlePad)
                                    .testTag("hub_doodle_button"),
                                shape = RoundedCornerShape(50),
                                color = HeroCoralOrange,
                                shadowElevation = 2.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Brush,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.NEPALI) "चित्र" else "Doodle",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Big Crisp White Toy-Box Game Cards in 2-Column Grid
            val rows = games.chunked(columns)
            items(rows) { rowGames ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowGames.forEach { game ->
                        ToyBoxGameCard(
                            gameId = game,
                            grade = grade,
                            language = lang,
                            progress = uiState.progressByGame[game.key],
                            onPlay = { onOpenGame(game) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat(columns - rowGames.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun KidHeroHeader(
    explorerName: String,
    buddy: AnimalBuddy,
    grade: GradeLevel,
    language: AppLanguage,
    onSpeakGreeting: () -> Unit,
    onQuickPlay: () -> Unit
) {
    val nameParts = explorerName.trim().split(" ", limit = 2)
    val line1 = (nameParts.firstOrNull() ?: "Aarav").uppercase()
    val line2 = nameParts.getOrNull(1)?.uppercase()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (line2 != null) "$line1\n$line2" else line1,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 31.sp,
                    lineHeight = 33.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = HeroCoralOrange,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (language == AppLanguage.NEPALI) {
                    "${AppStrings.gradeLabel(grade, language)} • कक्षा २: २ महिना"
                } else {
                    "${AppStrings.gradeLabel(grade, language)} • 2 Mo to Class 2"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = KidInkBlack,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TactileSafariButton(
                    text = AppStrings.heroCtaPlay(language),
                    onClick = onQuickPlay,
                    containerColor = KidInkBlack,
                    testTag = "hero_quick_play_button",
                    leadingContent = {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = SafariLime,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                )

                Surface(
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("hero_speak_button"),
                    shape = CircleShape,
                    color = JungleSurface,
                    shadowElevation = 2.dp
                ) {
                    IconButton(onClick = onSpeakGreeting) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Hear safari greeting",
                            tint = HeroCoralOrange
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.width(10.dp))

        BuddyAvatar(
            buddy = buddy,
            size = 118.dp,
            borderColor = Color.White,
            animateBob = true
        )
    }
}

@Composable
private fun FloatingKidStatsBar(
    grade: GradeLevel,
    language: AppLanguage,
    totalStars: Int,
    unlockedStickers: Int,
    totalStickers: Int,
    onTapStars: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = JungleSurface,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Stat 1: Quest / Countdown
            StatChipColumn(
                iconBg = MangoSunshineContainer,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = MangoSunshine,
                        modifier = Modifier.size(20.dp)
                    )
                },
                value = if (language == AppLanguage.NEPALI) "२ महिना" else "2 Months",
                label = if (language == AppLanguage.NEPALI) "कक्षा २" else "To Class 2",
                modifier = Modifier.weight(1f)
            )

            // Stat 2: Stars
            StatChipColumn(
                iconBg = HeroCoralOrange,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                },
                value = totalStars.toString(),
                label = if (language == AppLanguage.NEPALI) "तारा" else "Stars",
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onTapStars)
            )

            // Stat 3: Stickers Gem
            StatChipColumn(
                iconBg = JungleEmeraldContainer,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = JungleEmerald,
                        modifier = Modifier.size(20.dp)
                    )
                },
                value = "$unlockedStickers/$totalStickers",
                label = if (language == AppLanguage.NEPALI) "स्टिकर" else "Stickers",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun StatChipColumn(
    iconBg: Color,
    icon: @Composable () -> Unit,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = KidInkBlack,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = ForestMutedInk,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ToyBoxGameCard(
    gameId: GameId,
    grade: GradeLevel,
    language: AppLanguage,
    progress: GameProgress?,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isMath = gameId.subject == SubjectArea.MATH
    val accent = when (gameId) {
        GameId.MANGO_MATH -> ToucanCoral
        GameId.MULTIPLY_SAFARI -> MangoSunshine
        GameId.RIVER_HOP -> LagoonTeal
        GameId.PARROT_PHONICS -> VinePurple
        GameId.MONKEY_SENTENCES -> JungleEmerald
    }
    val stageBg = when (gameId) {
        GameId.MANGO_MATH -> ToucanCoralContainer
        GameId.MULTIPLY_SAFARI -> MangoSunshineContainer
        GameId.RIVER_HOP -> LagoonTealContainer
        GameId.PARROT_PHONICS -> VinePurpleContainer
        GameId.MONKEY_SENTENCES -> JungleEmeraldContainer
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(26.dp))
            .clickable(onClick = onPlay)
            .testTag("game_card_${gameId.key}"),
        shape = RoundedCornerShape(26.dp),
        color = JungleSurface,
        border = BorderStroke(1.5.dp, Color.White),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Big vibrant cartoon mascot stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(108.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(stageBg.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = AppStrings.subjectLabel(isMath, language),
                        style = MaterialTheme.typography.labelMedium,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }

                when (gameId) {
                    GameId.MANGO_MATH -> CartoonMangoMascot(size = 82.dp)
                    GameId.MULTIPLY_SAFARI -> CartoonTigerMultiplyMascot(size = 82.dp)
                    GameId.RIVER_HOP -> CartoonFrogHopMascot(size = 82.dp)
                    GameId.PARROT_PHONICS -> CartoonParrotMascot(size = 82.dp)
                    GameId.MONKEY_SENTENCES -> CartoonMonkeyMascot(size = 82.dp)
                }
            }

            // Concise bold title kids recognize right away
            Text(
                text = AppStrings.gameTitle(gameId, language),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                ),
                color = KidInkBlack,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.height(42.dp)
            )

            StarRatingRow(
                earnedStars = progress?.bestStars ?: 0,
                starSize = 20.dp
            )

            // Big friendly Play pill button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .minimumInteractiveComponentSize()
                    .clickable(onClick = onPlay)
                    .testTag("play_button_${gameId.key}"),
                shape = RoundedCornerShape(50),
                color = accent
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = AppStrings.startButton(language),
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
