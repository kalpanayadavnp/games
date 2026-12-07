package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.StickerCatalog
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.StarCountBadge
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.JungleSurfaceVariant
import com.example.ui.theme.MangoSunshine
import com.example.viewmodel.MainUiState

@Composable
fun StickerAlbumScreen(
    uiState: MainUiState,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHub)

    val profile = uiState.activeProfile
    val lang = uiState.language
    val buddy = AnimalBuddy.fromKey(profile?.buddyKey ?: AnimalBuddy.LION.key)
    val unlockedKeys = uiState.unlockedStickers.map { it.stickerKey }.toSet()
    val totalCount = StickerCatalog.all.size
    val unlockedCount = unlockedKeys.size

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0.0f to com.example.ui.theme.SafariLimeSoft,
                    0.28f to com.example.ui.theme.SafariCanvasMint,
                    1.0f to com.example.ui.theme.SafariCanvasMint
                )
            ),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BuddyAvatar(buddy = buddy, size = 50.dp, animateBob = true)
                        Column {
                            Text(
                                text = AppStrings.stickerAlbumTitle(lang),
                                style = MaterialTheme.typography.headlineSmall,
                                color = ForestInk
                            )
                            Text(
                                text = profile?.name ?: "Aarav Yadav",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestMutedInk
                            )
                        }
                    }
                    StarCountBadge(stars = profile?.totalStars ?: 0)
                }

                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = JungleSurface,
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = AppStrings.unlockedCountText(unlockedCount, totalCount, lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = ForestInk
                            )
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = MangoSunshine
                            )
                        }
                        LinearProgressIndicator(
                            progress = { if (totalCount > 0) unlockedCount.toFloat() / totalCount else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(50)),
                            color = JungleEmerald,
                            trackColor = JungleSurfaceVariant
                        )
                    }
                }
            }
        }

        items(StickerCatalog.all, key = { it.key }) { sticker ->
            val unlocked = sticker.key in unlockedKeys
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sticker_card_${sticker.key}"),
                shape = RoundedCornerShape(24.dp),
                color = if (unlocked) JungleSurface else JungleSurfaceVariant.copy(alpha = 0.7f),
                border = BorderStroke(
                    width = if (unlocked) 2.dp else 1.5.dp,
                    color = if (unlocked) sticker.accentColor else JungleSandBorder
                ),
                shadowElevation = if (unlocked) 3.dp else 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(
                                if (unlocked) sticker.accentColor.copy(alpha = 0.16f)
                                else JungleSandBorder.copy(alpha = 0.35f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (unlocked) sticker.icon else Icons.Rounded.Lock,
                            contentDescription = sticker.localizedTitle(lang),
                            tint = if (unlocked) sticker.accentColor else ForestMutedInk,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = sticker.localizedTitle(lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) ForestInk else ForestMutedInk,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (unlocked) AppStrings.unlockedBadge(lang) else sticker.localizedHint(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (unlocked) JungleEmerald else ForestMutedInk,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
