package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.Screen
import com.example.data.local.AppLanguage
import com.example.data.model.NetworkActivityState
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusRed
import kotlin.math.roundToInt

object TutorialTargetRegistry {
    val targets = mutableStateMapOf<String, Rect>()

    fun updateTarget(key: String, bounds: Rect) {
        targets[key] = bounds
    }

    fun removeTarget(key: String) {
        targets.remove(key)
    }

    fun getTarget(key: String): Rect? = targets[key]
}

fun Modifier.tutorialHighlight(key: String): Modifier = this.onGloballyPositioned { coordinates ->
    if (coordinates.isAttached) {
        TutorialTargetRegistry.updateTarget(key, coordinates.boundsInRoot())
    }
}

enum class TourStepId {
    FETCH_ALL,               // 1. Dashboard Fetch All
    NAV_TELEGRAM,            // 2. Open Telegram Proxies
    TELEGRAM_FETCH_PING,     // 3. Dedicated Fetch & Ping on Telegram
    NAV_V2RAY,               // 4. Open V2Ray Section
    V2RAY_TEST_ALL,          // 5. Test All V2Ray Latency
    WORKING_ONLY_FILTER,     // 6. Working Only Filter Chip
    MULTI_SELECT_ACTIVATE,   // 7A. Tap Multi-Select icon
    MULTI_SELECT_ITEMS,      // 7B. Select configs with checkbox or All
    MULTI_SELECT_COPY,       // 7C. Tap Copy Selected
    MULTI_SELECT_DONE,       // 7D. Copy completed explanation
    SAFE_CLEANUP,            // 8. Red trash icon safe cleanup
    INDIVIDUAL_COPY,         // 9. Single config copy
    TOUR_COMPLETED           // 10. Settings & Wrap up
}

data class TourStepConfig(
    val id: TourStepId,
    val targetKey: String?,
    val expectedScreen: Screen,
    val title: (AppLanguage) -> String,
    val description: (AppLanguage) -> String,
    val stepIndex: Int,
    val totalSteps: Int = 8
)

@Composable
fun InteractiveTourOverlay(
    language: AppLanguage,
    currentScreen: Screen,
    activityState: NetworkActivityState,
    isSelectionMode: Boolean,
    selectedItemsCount: Int,
    onNavigateToScreen: (Screen) -> Unit,
    onFinishTour: () -> Unit,
    onSkipTour: () -> Unit
) {
    var activeStepId by remember { mutableStateOf(TourStepId.FETCH_ALL) }

    // Map of tour steps
    val steps = remember {
        listOf(
            TourStepConfig(
                id = TourStepId.FETCH_ALL,
                targetKey = "fetch_all",
                expectedScreen = Screen.HOME,
                title = { AppStrings.tourStep1Title(it) },
                description = { AppStrings.tourStep1Desc(it) },
                stepIndex = 1
            ),
            TourStepConfig(
                id = TourStepId.NAV_TELEGRAM,
                targetKey = "dedicated_sections",
                expectedScreen = Screen.HOME,
                title = { AppStrings.tourStep2Title(it) },
                description = { AppStrings.tourStep2Desc(it) },
                stepIndex = 2
            ),
            TourStepConfig(
                id = TourStepId.TELEGRAM_FETCH_PING,
                targetKey = "refresh_proxies_btn",
                expectedScreen = Screen.TELEGRAM_PROXIES,
                title = { AppStrings.tourStep3Title(it) },
                description = { AppStrings.tourStep3Desc(it) },
                stepIndex = 3
            ),
            TourStepConfig(
                id = TourStepId.NAV_V2RAY,
                targetKey = "refresh_v2ray_btn",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep4Title(it) },
                description = { AppStrings.tourStep4Desc(it) },
                stepIndex = 4
            ),
            TourStepConfig(
                id = TourStepId.V2RAY_TEST_ALL,
                targetKey = "test_all_v2ray_btn",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep5Title(it) },
                description = { AppStrings.tourStep5Desc(it) },
                stepIndex = 5
            ),
            TourStepConfig(
                id = TourStepId.WORKING_ONLY_FILTER,
                targetKey = "filter_working_only",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep6Title(it) },
                description = { AppStrings.tourStep6Desc(it) },
                stepIndex = 6
            ),
            TourStepConfig(
                id = TourStepId.MULTI_SELECT_ACTIVATE,
                targetKey = "toggle_selection_mode",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep7ATitle(it) },
                description = { AppStrings.tourStep7ADesc(it) },
                stepIndex = 7
            ),
            TourStepConfig(
                id = TourStepId.MULTI_SELECT_ITEMS,
                targetKey = "toggle_selection_mode",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep7BTitle(it) },
                description = { AppStrings.tourStep7BDesc(it) },
                stepIndex = 7
            ),
            TourStepConfig(
                id = TourStepId.MULTI_SELECT_COPY,
                targetKey = "copy_selected_btn",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep7CTitle(it) },
                description = { AppStrings.tourStep7CDesc(it) },
                stepIndex = 7
            ),
            TourStepConfig(
                id = TourStepId.MULTI_SELECT_DONE,
                targetKey = null,
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep7DTitle(it) },
                description = { AppStrings.tourStep7DDesc(it) },
                stepIndex = 7
            ),
            TourStepConfig(
                id = TourStepId.SAFE_CLEANUP,
                targetKey = "delete_unavailable_v2ray",
                expectedScreen = Screen.V2RAY_CONFIGS,
                title = { AppStrings.tourStep8Title(it) },
                description = { AppStrings.tourStep8Desc(it) },
                stepIndex = 8
            ),
            TourStepConfig(
                id = TourStepId.TOUR_COMPLETED,
                targetKey = null,
                expectedScreen = Screen.HOME,
                title = { AppStrings.tourStep10Title(it) },
                description = { AppStrings.tourStep10Desc(it) },
                stepIndex = 8
            )
        )
    }

    val currentConfig = steps.firstOrNull { it.id == activeStepId } ?: steps.first()

    // Ensure the expected screen is active for the current step
    LaunchedEffect(currentConfig.expectedScreen) {
        if (currentScreen != currentConfig.expectedScreen) {
            onNavigateToScreen(currentConfig.expectedScreen)
        }
    }

    // Auto-advance triggers for interactive user actions
    LaunchedEffect(activityState, activeStepId) {
        if (activeStepId == TourStepId.FETCH_ALL && activityState == NetworkActivityState.COMPLETED) {
            activeStepId = TourStepId.NAV_TELEGRAM
        }
    }

    LaunchedEffect(isSelectionMode, activeStepId) {
        if (activeStepId == TourStepId.MULTI_SELECT_ACTIVATE && isSelectionMode) {
            activeStepId = TourStepId.MULTI_SELECT_ITEMS
        }
    }

    LaunchedEffect(selectedItemsCount, activeStepId) {
        if (activeStepId == TourStepId.MULTI_SELECT_ITEMS && selectedItemsCount > 0) {
            activeStepId = TourStepId.MULTI_SELECT_COPY
        }
    }

    // Target rect lookup
    val targetRect = currentConfig.targetKey?.let { TutorialTargetRegistry.getTarget(it) }

    // Pulse animation for target outline
    val pulseAnim = remember { Animatable(0f) }
    LaunchedEffect(activeStepId) {
        pulseAnim.snapTo(0f)
        pulseAnim.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
    }

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("interactive_tour_overlay")
    ) {
        val screenWidthPx = with(density) { maxWidth.toPx() }
        val screenHeightPx = with(density) { maxHeight.toPx() }

        // Dim Scrim Canvas with Clear BlendMode cutout around target
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            // Draw dim background
            drawRect(color = Color.Black.copy(alpha = 0.72f))

            if (targetRect != null && targetRect.width > 0 && targetRect.height > 0) {
                val paddingPx = 8.dp.toPx()
                val cutoutLeft = (targetRect.left - paddingPx).coerceAtLeast(0f)
                val cutoutTop = (targetRect.top - paddingPx).coerceAtLeast(0f)
                val cutoutRight = (targetRect.right + paddingPx).coerceAtMost(size.width)
                val cutoutBottom = (targetRect.bottom + paddingPx).coerceAtMost(size.height)
                val cutoutWidth = (cutoutRight - cutoutLeft).coerceAtLeast(10f)
                val cutoutHeight = (cutoutBottom - cutoutTop).coerceAtLeast(10f)

                // Cut out target with BlendMode.Clear
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(cutoutLeft, cutoutTop),
                    size = Size(cutoutWidth, cutoutHeight),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    blendMode = BlendMode.Clear
                )

                // Glowing pulsing border around target
                val strokeWidth = (2.dp + 2.dp * pulseAnim.value).toPx()
                val pulseAlpha = 0.5f + (pulseAnim.value * 0.5f)
                drawRoundRect(
                    color = CyberBlue.copy(alpha = pulseAlpha),
                    topLeft = Offset(cutoutLeft, cutoutTop),
                    size = Size(cutoutWidth, cutoutHeight),
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(width = strokeWidth)
                )
            }
        }

        // Invisible touch blocker for the area outside the target:
        // Touches inside targetRect are not consumed and fall through to the real buttons!
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(targetRect) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            val pos = event.changes.firstOrNull()?.position ?: Offset.Zero
                            val isInsideTarget = targetRect != null && targetRect.contains(pos)
                            if (!isInsideTarget) {
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
        )

        // Tooltip Card positioning
        // Calculate safe position above or below target, strictly within safe insets
        val isTargetInBottomHalf = if (targetRect != null) {
            targetRect.center.y > screenHeightPx * 0.45f
        } else {
            false
        }

        val cardAlignment = if (targetRect == null) {
            Alignment.Center
        } else if (isTargetInBottomHalf) {
            Alignment.TopCenter
        } else {
            Alignment.BottomCenter
        }

        val cardVerticalPadding = if (targetRect == null) 16.dp else 24.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = cardVerticalPadding),
            contentAlignment = cardAlignment
        ) {
            TourTooltipCard(
                stepConfig = currentConfig,
                language = language,
                activityState = activityState,
                onNext = {
                    val currentIndex = steps.indexOf(currentConfig)
                    if (currentIndex < steps.lastIndex) {
                        activeStepId = steps[currentIndex + 1].id
                    } else {
                        onFinishTour()
                    }
                },
                onBack = {
                    val currentIndex = steps.indexOf(currentConfig)
                    if (currentIndex > 0) {
                        activeStepId = steps[currentIndex - 1].id
                    }
                },
                canGoBack = steps.indexOf(currentConfig) > 0,
                onSkip = onSkipTour,
                onRetry = {
                    // Retry action for current step
                }
            )
        }
    }
}

@Composable
private fun TourTooltipCard(
    stepConfig: TourStepConfig,
    language: AppLanguage,
    activityState: NetworkActivityState,
    onNext: () -> Unit,
    onBack: () -> Unit,
    canGoBack: Boolean,
    onSkip: () -> Unit,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .testTag("tour_tooltip_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.5.dp,
            CyberBlue.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Step Badge & Skip Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Step Pill
                Box(
                    modifier = Modifier
                        .background(CyberBlue.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                        .border(1.dp, CyberBlue.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = AppStrings.tutorialStepCounter(language, stepConfig.stepIndex, stepConfig.totalSteps),
                        color = CyberBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.height(32.dp).testTag("tour_skip_btn")
                ) {
                    Text(
                        text = AppStrings.tutorialSkip(language),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = stepConfig.title(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Description (Scrollable if text exceeds standard height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 160.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stepConfig.description(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp,
                    fontSize = 13.sp
                )
            }

            // Error notice if network failed during fetch
            if (activityState == NetworkActivityState.ERROR && stepConfig.id == TourStepId.FETCH_ALL) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StatusRed.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .border(1.dp, StatusRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = AppStrings.tutorialNetworkError(language),
                        color = StatusRed,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons Row (Guaranteed touch height & safe padding)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (canGoBack) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("tour_back_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppStrings.tutorialBack(language),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                val isFinalStep = stepConfig.id == TourStepId.TOUR_COMPLETED
                Button(
                    onClick = onNext,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(44.dp)
                        .testTag("tour_next_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CyberBlue,
                        contentColor = Color(0xFF040A18)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isFinalStep) AppStrings.tutorialFinish(language) else AppStrings.tutorialNext(language),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isFinalStep) Icons.Default.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
