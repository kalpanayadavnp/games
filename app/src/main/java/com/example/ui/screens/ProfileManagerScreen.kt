package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.GradeLevel
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.GradeTogglePill
import com.example.ui.components.StarCountBadge
import com.example.ui.components.TactileSafariButton
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleBackground
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.JungleSurfaceVariant
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.SoftErrorRed
import com.example.viewmodel.MainUiState

@Composable
fun ProfileManagerScreen(
    uiState: MainUiState,
    onSwitchProfile: (Long) -> Unit,
    onCreateProfile: (String, AnimalBuddy, GradeLevel) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onBackToHub: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHub)

    val lang = uiState.language
    var newName by remember { mutableStateOf("") }
    var selectedBuddy by remember { mutableStateOf(AnimalBuddy.ELEPHANT) }
    var selectedGrade by remember { mutableStateOf(GradeLevel.BRIDGE_TO_CLASS_2) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    0.0f to com.example.ui.theme.SafariLimeSoft,
                    0.26f to com.example.ui.theme.SafariCanvasMint,
                    1.0f to com.example.ui.theme.SafariCanvasMint
                )
            ),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = AppStrings.explorersTitle(lang),
                    style = MaterialTheme.typography.headlineMedium,
                    color = ForestInk
                )
                Text(
                    text = AppStrings.explorersSubtitle(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = ForestMutedInk
                )
            }
        }

        items(uiState.profiles, key = { it.id }) { profile ->
            val isActive = profile.id == uiState.activeProfile?.id
            val buddy = AnimalBuddy.fromKey(profile.buddyKey)
            val grade = GradeLevel.fromInt(profile.gradeLevel)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .minimumInteractiveComponentSize()
                    .clickable { onSwitchProfile(profile.id) }
                    .testTag("explorer_profile_${profile.id}"),
                shape = RoundedCornerShape(24.dp),
                color = if (isActive) JungleEmeraldContainer else JungleSurface,
                border = BorderStroke(
                    width = if (isActive) 2.5.dp else 1.5.dp,
                    color = if (isActive) JungleEmerald else JungleSandBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        BuddyAvatar(buddy = buddy, size = 54.dp, animateBob = isActive)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = profile.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = ForestInk
                            )
                            Text(
                                text = "${AppStrings.gradeLabel(grade, lang)} • ${buddy.localizedName(lang)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ForestMutedInk
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StarCountBadge(stars = profile.totalStars)
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Active explorer",
                                tint = JungleEmerald,
                                modifier = Modifier.size(28.dp)
                            )
                        } else if (uiState.profiles.size > 1) {
                            IconButton(
                                onClick = { onDeleteProfile(profile.id) },
                                modifier = Modifier.testTag("delete_profile_${profile.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove explorer",
                                    tint = SoftErrorRed
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                color = JungleSurface,
                border = BorderStroke(2.dp, JungleSandBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = JungleEmerald
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppStrings.addExplorerTitle(lang),
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk
                        )
                    }

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { if (it.length <= 22) newName = it },
                        label = { Text(if (lang == AppLanguage.NEPALI) "बच्चाको नाम" else "Child's Name") },
                        placeholder = { Text(if (lang == AppLanguage.NEPALI) "जस्तै: आरव यादव" else "e.g., Aarav Yadav") },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = JungleEmerald,
                            unfocusedBorderColor = JungleSandBorder,
                            focusedContainerColor = JungleBackground,
                            unfocusedContainerColor = JungleBackground
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_explorer_name_input")
                    )

                    Text(
                        text = if (lang == AppLanguage.NEPALI) "जनावर साथी छान्नुहोस्" else "Choose an Animal Buddy",
                        style = MaterialTheme.typography.titleMedium,
                        color = ForestInk
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(AnimalBuddy.entries) { buddy ->
                            val selected = buddy == selectedBuddy
                            Surface(
                                modifier = Modifier
                                    .width(104.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedBuddy = buddy }
                                    .testTag("pick_buddy_${buddy.key}"),
                                shape = RoundedCornerShape(20.dp),
                                color = if (selected) JungleEmeraldContainer else JungleSurfaceVariant,
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.5.dp,
                                    color = if (selected) JungleEmerald else JungleSandBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BuddyAvatar(
                                        buddy = buddy,
                                        size = 56.dp,
                                        borderColor = if (selected) JungleEmerald else MangoSunshine
                                    )
                                    Text(
                                        text = buddy.localizedName(lang),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ForestInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            GradeTogglePill(
                                selectedGrade = selectedGrade,
                                language = lang,
                                onSelectGrade = { selectedGrade = it }
                            )
                        }
                    }

                    TactileSafariButton(
                        text = AppStrings.joinSafariButton(lang),
                        onClick = {
                            onCreateProfile(newName, selectedBuddy, selectedGrade)
                            newName = ""
                        },
                        enabled = newName.trim().isNotEmpty(),
                        containerColor = JungleEmerald,
                        testTag = "create_explorer_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
