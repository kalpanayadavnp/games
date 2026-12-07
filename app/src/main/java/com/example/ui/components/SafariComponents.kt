package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.GradeLevel
import com.example.ui.theme.ForestInk
import com.example.ui.theme.HeroCoralOrange
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.JungleSurfaceVariant
import com.example.ui.theme.KidInkBlack
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.MangoSunshineContainer
import com.example.ui.theme.OnMangoSunshineContainer

@DrawableRes
fun AnimalBuddy.drawableRes(): Int = when (this) {
    AnimalBuddy.AARAV -> R.drawable.img_aarav_cartoon
    AnimalBuddy.LION -> R.drawable.img_buddy_lion
    AnimalBuddy.ELEPHANT -> R.drawable.img_buddy_elephant
    AnimalBuddy.TOUCAN -> R.drawable.img_buddy_toucan
}

@Composable
fun BuddyAvatar(
    buddy: AnimalBuddy,
    size: Dp = 48.dp,
    borderColor: Color = Color.White,
    animateBob: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bobOffset = if (animateBob) {
        val transition = rememberInfiniteTransition(label = "buddyBob")
        val offset by transition.animateFloat(
            initialValue = 0f,
            targetValue = -8f,
            animationSpec = infiniteRepeatable(
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "bobY"
        )
        offset
    } else 0f

    Surface(
        modifier = modifier
            .size(size)
            .graphicsLayer { translationY = bobOffset },
        shape = CircleShape,
        color = JungleSurface,
        border = BorderStroke(3.dp, borderColor),
        shadowElevation = 4.dp
    ) {
        Image(
            painter = painterResource(id = buddy.drawableRes()),
            contentDescription = buddy.displayName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}

@Composable
fun StarCountBadge(
    stars: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.heightIn(min = 40.dp),
        shape = RoundedCornerShape(50),
        color = JungleSurface,
        border = BorderStroke(1.5.dp, MangoSunshine),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars earned",
                tint = MangoSunshine,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = stars.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = OnMangoSunshineContainer,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

@Composable
fun StarRatingRow(
    earnedStars: Int,
    maxStars: Int = 3,
    starSize: Dp = 20.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val filled = i <= earnedStars
            Icon(
                imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = if (filled) MangoSunshine else JungleSandBorder,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 42.dp)
            .clip(RoundedCornerShape(50))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onToggle)
            .testTag("language_toggle_button"),
        shape = RoundedCornerShape(50),
        color = JungleSurface,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = "Switch English and Nepali",
                tint = HeroCoralOrange,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (language == AppLanguage.NEPALI) "नेपाली" else "EN",
                style = MaterialTheme.typography.labelLarge,
                color = KidInkBlack,
                maxLines = 1
            )
        }
    }
}

@Composable
fun GradeTogglePill(
    selectedGrade: GradeLevel,
    language: AppLanguage = AppLanguage.ENGLISH,
    onSelectGrade: (GradeLevel) -> Unit,
    modifier: Modifier = Modifier
) {
    val ordered = listOf(
        GradeLevel.CLASS_1,
        GradeLevel.BRIDGE_TO_CLASS_2,
        GradeLevel.CLASS_2
    )
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ordered.forEach { grade ->
            val selected = grade == selectedGrade
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .minimumInteractiveComponentSize()
                    .clickable { onSelectGrade(grade) }
                    .testTag("grade_toggle_${grade.number}"),
                shape = RoundedCornerShape(50),
                color = if (selected) KidInkBlack else JungleSurface,
                shadowElevation = if (selected) 3.dp else 1.5.dp
            ) {
                Text(
                    text = AppStrings.gradeLabel(grade, language),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else KidInkBlack,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun SoundToggleButton(
    isMuted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(44.dp)
            .testTag("sound_toggle_button"),
        shape = CircleShape,
        color = if (isMuted) JungleSurfaceVariant else JungleSurface,
        shadowElevation = 2.dp
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = if (isMuted) "Unmute sound and voice" else "Mute sound and voice",
                tint = if (isMuted) ForestInk else JungleEmerald
            )
        }
    }
}

@Composable
fun NotificationBellButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .size(44.dp)
            .testTag("notification_bell_button"),
        shape = CircleShape,
        color = JungleSurface,
        shadowElevation = 2.dp
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = "Customize study reminders",
                tint = HeroCoralOrange
            )
        }
    }
}

@Composable
fun TactileSafariButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color = JungleEmerald,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String,
    leadingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.95f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "tactileScale"
    )

    val bottomRimColor = containerColor.copy(alpha = 0.72f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .background(if (enabled) bottomRimColor else JungleSandBorder)
            .padding(bottom = 4.dp)
            .clip(RoundedCornerShape(50))
            .background(if (enabled) containerColor else JungleSurfaceVariant)
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                enabled = enabled,
                onClick = onClick
            )
            .testTag(testTag)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) contentColor else ForestInk.copy(alpha = 0.45f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ListenPromptPill(
    label: String = "Listen",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .testTag("listen_again_button"),
        shape = RoundedCornerShape(50),
        color = JungleSurface,
        border = BorderStroke(2.dp, JungleEmerald),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MangoSunshineContainer)
                    .border(1.dp, MangoSunshine, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = OnMangoSunshineContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = JungleEmerald
            )
        }
    }
}
