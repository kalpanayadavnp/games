package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.curriculum.SafariQuestion
import com.example.data.AppLanguage
import com.example.ui.components.BuddyAvatar
import com.example.ui.components.CartoonMonkeyMascot
import com.example.ui.components.CartoonParrotMascot
import com.example.ui.components.CartoonTigerMultiplyMascot
import com.example.ui.theme.ForestInk
import com.example.ui.theme.ForestMutedInk
import com.example.ui.theme.JungleEmerald
import com.example.ui.theme.JungleEmeraldContainer
import com.example.ui.theme.JungleSandBorder
import com.example.ui.theme.JungleSurface
import com.example.ui.theme.JungleSurfaceVariant
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LagoonTealContainer
import com.example.ui.theme.MangoSunshine
import com.example.ui.theme.MangoSunshineContainer
import com.example.ui.theme.OnLagoonTealContainer
import com.example.ui.theme.OnMangoSunshineContainer
import com.example.ui.theme.SoftRetryAmber
import com.example.ui.theme.ToucanCoral
import com.example.ui.theme.ToucanCoralContainer
import com.example.ui.theme.VinePurple
import com.example.ui.theme.VinePurpleContainer
import com.example.viewmodel.GameSessionState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiplySafariBoard(
    question: SafariQuestion.MultiplySafari,
    state: GameSessionState,
    onSelectAnswer: (String) -> Unit,
    onTapBasket: (Int) -> Unit
) {
    val lang = state.language
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = JungleSurface,
            border = BorderStroke(2.dp, MangoSunshine),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CartoonTigerMultiplyMascot(
                        excited = state.isQuestionSolved,
                        size = 72.dp
                    )
                    Column {
                        val eqText = if (question.isMissingFactor) {
                            "${question.groups} × ${if (state.isQuestionSolved) question.correctAnswer else "?"} = ${question.groups * question.perGroup}"
                        } else {
                            "${question.groups} × ${question.perGroup} = ${if (state.isQuestionSolved) question.correctAnswer else "?"}"
                        }
                        Text(
                            text = eqText,
                            style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp),
                            color = ForestInk
                        )
                        Text(
                            text = if (lang == AppLanguage.NEPALI) {
                                "टोकरी थिचेर फड्को गन्नुहोस्!"
                            } else {
                                "Tap baskets to skip-count!"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestMutedInk
                        )
                    }
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(question.groups) { basketIdx ->
                        val tapped = basketIdx in state.tappedBasketIndices
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .minimumInteractiveComponentSize()
                                .clickable { onTapBasket(basketIdx) }
                                .testTag("multiply_basket_$basketIdx"),
                            shape = RoundedCornerShape(16.dp),
                            color = if (tapped) MangoSunshineContainer else JungleSurfaceVariant,
                            border = BorderStroke(1.5.dp, if (tapped) MangoSunshine else JungleSandBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBasket,
                                    contentDescription = null,
                                    tint = if (tapped) MangoSunshine else JungleEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "${question.perGroup}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ForestInk
                                )
                            }
                        }
                    }
                }

                if (state.tappedBasketIndices.isNotEmpty()) {
                    val sumSoFar = state.tappedBasketIndices.size * question.perGroup
                    Text(
                        text = if (lang == AppLanguage.NEPALI) {
                            "${state.tappedBasketIndices.size} टोकरी = $sumSoFar"
                        } else {
                            "${state.tappedBasketIndices.size} basket${if (state.tappedBasketIndices.size == 1) "" else "s"} = $sumSoFar"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = JungleEmerald
                    )
                }
            }
        }

        NumberChoiceGrid(
            options = question.options,
            correctAnswer = question.correctAnswer,
            wrongChoices = state.wrongChoicesThisQuestion,
            isSolved = state.isQuestionSolved,
            accentColor = MangoSunshine,
            onSelect = onSelectAnswer
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MangoMathBoard(
    question: SafariQuestion.MangoMath,
    state: GameSessionState,
    onSelectAnswer: (String) -> Unit,
    onTapMangoCount: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = JungleSurface,
            border = BorderStroke(2.dp, JungleSandBorder),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "${question.leftValue}  ${if (question.isAddition) "+" else "−"}  ${question.rightValue}  =  ${if (state.isQuestionSolved) question.correctAnswer else "?"}",
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                    color = ForestInk,
                    textAlign = TextAlign.Center
                )

                if (!question.useTensBlocks) {
                    VisualFruitCounter(
                        leftValue = question.leftValue,
                        rightValue = question.rightValue,
                        isAddition = question.isAddition,
                        countedItems = state.countedItems,
                        language = state.language,
                        onTapMango = onTapMangoCount
                    )
                } else {
                    VisualTensAndOnesHelper(
                        leftValue = question.leftValue,
                        rightValue = question.rightValue,
                        isAddition = question.isAddition,
                        language = state.language
                    )
                }
            }
        }

        NumberChoiceGrid(
            options = question.options,
            correctAnswer = question.correctAnswer,
            wrongChoices = state.wrongChoicesThisQuestion,
            isSolved = state.isQuestionSolved,
            accentColor = ToucanCoral,
            onSelect = onSelectAnswer
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualFruitCounter(
    leftValue: Int,
    rightValue: Int,
    isAddition: Boolean,
    countedItems: Int,
    language: AppLanguage,
    onTapMango: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (isAddition) {
                if (language == AppLanguage.NEPALI) "आँप थिचेर गन्नुहोस्! ($countedItems गनियो)" else "Tap mangoes to count! ($countedItems tapped)"
            } else {
                if (language == AppLanguage.NEPALI) "फिक्का आँप घटाइएका हुन्" else "Faded mangoes are taken away"
            },
            style = MaterialTheme.typography.labelMedium,
            color = ForestMutedInk
        )

        if (isAddition) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = MangoSunshineContainer.copy(alpha = 0.65f)
                ) {
                    FlowRow(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(leftValue) {
                            MangoToken(crossedOut = false, onClick = onTapMango)
                        }
                    }
                }
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ToucanCoral
                )
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = JungleEmeraldContainer.copy(alpha = 0.65f)
                ) {
                    FlowRow(
                        modifier = Modifier.padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        repeat(rightValue) {
                            MangoToken(crossedOut = false, onClick = onTapMango)
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MangoSunshineContainer.copy(alpha = 0.55f)
            ) {
                FlowRow(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val remaining = (leftValue - rightValue).coerceAtLeast(0)
                    repeat(leftValue) { idx ->
                        MangoToken(crossedOut = idx >= remaining, onClick = onTapMango)
                    }
                }
            }
        }
    }
}

@Composable
private fun MangoToken(
    crossedOut: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .alpha(if (crossedOut) 0.35f else 1f)
            .clip(CircleShape)
            .background(if (crossedOut) JungleSandBorder else MangoSunshine)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (crossedOut) Icons.Rounded.Close else Icons.Rounded.Eco,
            contentDescription = null,
            tint = if (crossedOut) ForestInk else Color.White,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun VisualTensAndOnesHelper(
    leftValue: Int,
    rightValue: Int,
    isAddition: Boolean,
    language: AppLanguage
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TensOnesGroup(value = leftValue, language = language, modifier = Modifier.weight(1f))
        Text(
            text = if (isAddition) "+" else "−",
            style = MaterialTheme.typography.headlineSmall,
            color = ToucanCoral
        )
        TensOnesGroup(value = rightValue, language = language, modifier = Modifier.weight(1f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TensOnesGroup(value: Int, language: AppLanguage, modifier: Modifier = Modifier) {
    val tens = value / 10
    val ones = value % 10
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = JungleSurfaceVariant
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (language == AppLanguage.NEPALI) "$tens दश • $ones एक" else "$tens tens • $ones ones",
                style = MaterialTheme.typography.labelMedium,
                color = ForestMutedInk
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(tens) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = JungleEmeraldContainer,
                        border = BorderStroke(1.dp, JungleEmerald)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = JungleEmerald,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "10",
                                style = MaterialTheme.typography.labelMedium,
                                color = ForestInk
                            )
                        }
                    }
                }
                repeat(ones) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(MangoSunshine)
                    )
                }
            }
        }
    }
}

@Composable
fun RiverHopBoard(
    question: SafariQuestion.RiverHop,
    state: GameSessionState,
    onSelectAnswer: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = LagoonTealContainer,
            border = BorderStroke(2.dp, LagoonTeal),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFB7ECF2))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val y1 = size.height * 0.35f
                        val y2 = size.height * 0.72f
                        val path = Path().apply {
                            moveTo(0f, y1)
                            cubicTo(size.width * 0.25f, y1 - 14f, size.width * 0.5f, y1 + 14f, size.width, y1)
                            moveTo(0f, y2)
                            cubicTo(size.width * 0.35f, y2 + 12f, size.width * 0.7f, y2 - 12f, size.width, y2)
                        }
                        drawPath(
                            path = path,
                            color = Color(0x660E9AA7),
                            style = Stroke(width = 5f, cap = StrokeCap.Round)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val total = state.totalQuestions.coerceAtLeast(1)
                        val activeStone = state.currentIndex.coerceIn(0, total - 1)
                        repeat(total) { stoneIdx ->
                            val reached = stoneIdx < activeStone
                            val current = stoneIdx == activeStone
                            Box(
                                modifier = Modifier.size(if (current) 42.dp else 28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(if (current) 42.dp else 26.dp),
                                    shape = CircleShape,
                                    color = when {
                                        current -> MangoSunshine
                                        reached -> JungleEmerald
                                        else -> Color.White
                                    },
                                    border = BorderStroke(2.dp, OnLagoonTealContainer.copy(alpha = 0.3f))
                                ) {
                                    if (current) {
                                        BuddyAvatar(buddy = state.buddy, size = 40.dp, animateBob = true)
                                    } else {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${stoneIdx + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (reached) Color.White else ForestInk
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EquationPill(text = question.leftText, highlighted = false)
                    Text(
                        text = question.operatorText,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnLagoonTealContainer
                    )
                    EquationPill(
                        text = if (question.rightText == "?" && state.isQuestionSolved) {
                            question.correctAnswer.toString()
                        } else {
                            question.rightText
                        },
                        highlighted = question.rightText == "?"
                    )
                    Text(
                        text = "=",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnLagoonTealContainer
                    )
                    EquationPill(
                        text = if (question.resultText == "?" && state.isQuestionSolved) {
                            question.correctAnswer.toString()
                        } else {
                            question.resultText
                        },
                        highlighted = question.resultText == "?"
                    )
                }
            }
        }

        NumberChoiceGrid(
            options = question.options,
            correctAnswer = question.correctAnswer,
            wrongChoices = state.wrongChoicesThisQuestion,
            isSolved = state.isQuestionSolved,
            accentColor = JungleEmerald,
            onSelect = onSelectAnswer
        )
    }
}

@Composable
private fun EquationPill(text: String, highlighted: Boolean) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (highlighted) MangoSunshine else JungleSurface,
        border = BorderStroke(2.dp, if (highlighted) MangoSunshine else JungleSandBorder),
        shadowElevation = 2.dp
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineMedium,
            color = if (highlighted) Color.White else ForestInk,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun NumberChoiceGrid(
    options: List<Int>,
    correctAnswer: Int,
    wrongChoices: Set<String>,
    isSolved: Boolean,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    val tilePalettes = listOf(
        MangoSunshineContainer to MangoSunshine,
        LagoonTealContainer to LagoonTeal,
        ToucanCoralContainer to ToucanCoral,
        VinePurpleContainer to VinePurple
    )

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        options.chunked(2).forEachIndexed { rowIdx, rowOptions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowOptions.forEachIndexed { colIdx, number ->
                    val palette = tilePalettes[(rowIdx * 2 + colIdx) % tilePalettes.size]
                    val key = number.toString()
                    val isWrong = key in wrongChoices
                    val isCorrectSolved = isSolved && number == correctAnswer

                    val bg = when {
                        isCorrectSolved -> JungleEmerald
                        isWrong -> JungleSurfaceVariant
                        else -> palette.first
                    }
                    val border = when {
                        isCorrectSolved -> JungleEmerald
                        isWrong -> SoftRetryAmber
                        else -> palette.second
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 76.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .minimumInteractiveComponentSize()
                            .clickable(enabled = !isSolved && !isWrong) { onSelect(key) }
                            .testTag("answer_option_$key"),
                        shape = RoundedCornerShape(22.dp),
                        color = bg,
                        border = BorderStroke(3.dp, border),
                        shadowElevation = if (isWrong) 0.dp else 4.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = when {
                                        isCorrectSolved -> Color.White
                                        isWrong -> ForestMutedInk
                                        else -> ForestInk
                                    }
                                )
                                if (isCorrectSolved) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Correct",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParrotPhonicsBoard(
    question: SafariQuestion.ParrotPhonics,
    state: GameSessionState,
    onTapTile: (Int) -> Unit,
    onRemoveLast: () -> Unit,
    onClear: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = JungleSurface,
            border = BorderStroke(2.dp, LagoonTeal),
            shadowElevation = 3.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CartoonParrotMascot(
                        excited = state.isQuestionSolved,
                        size = 66.dp
                    )
                    Column(horizontalAlignment = Alignment.Start) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = LagoonTealContainer
                        ) {
                            Text(
                                text = question.clueCategory,
                                style = MaterialTheme.typography.labelMedium,
                                color = OnLagoonTealContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = question.clueDescription,
                            style = MaterialTheme.typography.titleLarge,
                            color = ForestInk
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    question.phonemeParts.forEachIndexed { idx, _ ->
                        val chosenIdx = state.builtTileIndices.getOrNull(idx)
                        val text = chosenIdx?.let { question.tileChoices.getOrNull(it) } ?: ""
                        val filled = text.isNotEmpty()
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 58.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                state.isQuestionSolved -> JungleEmerald
                                filled -> MangoSunshineContainer
                                else -> JungleSurfaceVariant
                            },
                            border = BorderStroke(
                                2.dp,
                                when {
                                    state.isQuestionSolved -> JungleEmerald
                                    filled -> MangoSunshine
                                    else -> JungleSandBorder
                                }
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (filled) text else "?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = when {
                                        state.isQuestionSolved -> Color.White
                                        filled -> OnMangoSunshineContainer
                                        else -> ForestMutedInk
                                    }
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = state.builtTileIndices.isNotEmpty() && !state.isQuestionSolved,
                    enter = fadeIn() + scaleIn()
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = onRemoveLast,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("phonics_backspace_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Remove last sound tile",
                                tint = ForestMutedInk
                            )
                        }
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("phonics_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Clear all sound tiles",
                                tint = ForestMutedInk
                            )
                        }
                    }
                }
            }
        }

        val phonicsPalettes = listOf(
            LagoonTealContainer to LagoonTeal,
            MangoSunshineContainer to MangoSunshine,
            ToucanCoralContainer to ToucanCoral,
            VinePurpleContainer to VinePurple,
            JungleEmeraldContainer to JungleEmerald
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            question.tileChoices.forEachIndexed { idx, tile ->
                val used = idx in state.builtTileIndices
                val palette = phonicsPalettes[idx % phonicsPalettes.size]
                Surface(
                    modifier = Modifier
                        .heightIn(min = 60.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .minimumInteractiveComponentSize()
                        .clickable(enabled = !used && !state.isQuestionSolved) { onTapTile(idx) }
                        .testTag("phonics_tile_$idx"),
                    shape = RoundedCornerShape(18.dp),
                    color = if (used) JungleSurfaceVariant else palette.first,
                    border = BorderStroke(
                        2.5.dp,
                        if (used) JungleSandBorder else palette.second
                    ),
                    shadowElevation = if (used) 0.dp else 3.dp
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tile,
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (used) ForestMutedInk.copy(alpha = 0.4f) else ForestInk
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MonkeyVineBoard(
    question: SafariQuestion,
    state: GameSessionState,
    onTapTile: (Int) -> Unit,
    onRemoveLast: () -> Unit,
    onClear: () -> Unit,
    onSelectSightWord: (String) -> Unit
) {
    val lang = state.language
    when (question) {
        is SafariQuestion.SentenceBuilder -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = JungleSurface,
                    border = BorderStroke(2.dp, JungleEmerald),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CartoonMonkeyMascot(
                                excited = state.isQuestionSolved,
                                size = 62.dp
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoStories,
                                        contentDescription = null,
                                        tint = JungleEmerald
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.NEPALI) {
                                            "शब्द मिलाएर वाक्य बनाउनुहोस्!"
                                        } else {
                                            "Tap word leaves in order!"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ForestInk
                                    )
                                }
                            }
                        }

                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(JungleSurfaceVariant)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            question.orderedWords.forEachIndexed { idx, _ ->
                                val chosenIdx = state.builtTileIndices.getOrNull(idx)
                                val word = chosenIdx?.let { question.scrambledWords.getOrNull(it) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        state.isQuestionSolved -> JungleEmerald
                                        word != null -> MangoSunshineContainer
                                        else -> Color.White
                                    },
                                    border = BorderStroke(
                                        1.5.dp,
                                        when {
                                            state.isQuestionSolved -> JungleEmerald
                                            word != null -> MangoSunshine
                                            else -> JungleSandBorder
                                        }
                                    )
                                ) {
                                    Text(
                                        text = word ?: "____",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = when {
                                            state.isQuestionSolved -> Color.White
                                            word != null -> ForestInk
                                            else -> ForestMutedInk
                                        },
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        if (state.builtTileIndices.isNotEmpty() && !state.isQuestionSolved) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconButton(
                                    onClick = onRemoveLast,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sentence_backspace_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "Undo last word",
                                        tint = ForestMutedInk
                                    )
                                }
                                IconButton(
                                    onClick = onClear,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("sentence_clear_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "Reset sentence",
                                        tint = ForestMutedInk
                                    )
                                }
                            }
                        }
                    }
                }

                val sentencePalettes = listOf(
                    JungleEmeraldContainer to JungleEmerald,
                    LagoonTealContainer to LagoonTeal,
                    MangoSunshineContainer to MangoSunshine,
                    ToucanCoralContainer to ToucanCoral,
                    VinePurpleContainer to VinePurple
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    question.scrambledWords.forEachIndexed { idx, word ->
                        val used = idx in state.builtTileIndices
                        val palette = sentencePalettes[idx % sentencePalettes.size]
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 54.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .minimumInteractiveComponentSize()
                                .clickable(enabled = !used && !state.isQuestionSolved) { onTapTile(idx) }
                                .testTag("sentence_tile_$idx"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (used) JungleSurfaceVariant else palette.first,
                            border = BorderStroke(
                                2.5.dp,
                                if (used) JungleSandBorder else palette.second
                            )
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = word,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (used) ForestMutedInk.copy(alpha = 0.4f) else ForestInk
                                )
                            }
                        }
                    }
                }
            }
        }

        is SafariQuestion.SightWordCatch -> {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MangoSunshineContainer,
                    border = BorderStroke(2.dp, MangoSunshine),
                    shadowElevation = 3.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CartoonMonkeyMascot(excited = state.isQuestionSolved, size = 62.dp)
                        Text(
                            text = if (lang == AppLanguage.NEPALI) "शब्द चिन्ने खेल!" else "Sight Word Leaf Catch!",
                            style = MaterialTheme.typography.titleLarge,
                            color = OnMangoSunshineContainer
                        )
                        Text(
                            text = question.contextSentence,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ForestInk,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (lang == AppLanguage.NEPALI) "सुनेको सही शब्दमा थिच्नुहोस्!" else "Tap the word you heard!",
                            style = MaterialTheme.typography.labelLarge,
                            color = JungleEmerald
                        )
                    }
                }

                val sightPalettes = listOf(
                    LagoonTealContainer to LagoonTeal,
                    ToucanCoralContainer to ToucanCoral,
                    VinePurpleContainer to VinePurple,
                    MangoSunshineContainer to MangoSunshine
                )
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    question.options.chunked(2).forEachIndexed { rowIdx, rowWords ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowWords.forEachIndexed { colIdx, word ->
                                val palette = sightPalettes[(rowIdx * 2 + colIdx) % sightPalettes.size]
                                val isWrong = word in state.wrongChoicesThisQuestion
                                val isCorrectSolved = state.isQuestionSolved && word == question.targetWord
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 74.dp)
                                        .clip(RoundedCornerShape(22.dp))
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = !state.isQuestionSolved && !isWrong) {
                                            onSelectSightWord(word)
                                        }
                                        .testTag("sight_word_$word"),
                                    shape = RoundedCornerShape(22.dp),
                                    color = when {
                                        isCorrectSolved -> JungleEmerald
                                        isWrong -> JungleSurfaceVariant
                                        else -> palette.first
                                    },
                                    border = BorderStroke(
                                        3.dp,
                                        when {
                                            isCorrectSolved -> JungleEmerald
                                            isWrong -> SoftRetryAmber
                                            else -> palette.second
                                        }
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = word,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = when {
                                                isCorrectSolved -> Color.White
                                                isWrong -> ForestMutedInk
                                                else -> ForestInk
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        else -> Unit
    }
}
