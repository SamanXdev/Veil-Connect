package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.AppLanguage
import com.example.ui.theme.AppStrings
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.StatusRed

data class TutorialStep(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun OnboardingTutorialDialog(
    language: AppLanguage,
    onDismiss: () -> Unit
) {
    var currentStepIndex by remember { mutableIntStateOf(0) } // 0 is Welcome Screen, 1..8 are tutorial steps
    val totalSteps = 8

    val steps = remember(language) {
        listOf(
            TutorialStep(
                title = AppStrings.tutorialStep1Title(language),
                description = AppStrings.tutorialStep1Desc(language),
                icon = Icons.Default.Home,
                accentColor = CyberBlue
            ),
            TutorialStep(
                title = AppStrings.tutorialStep2Title(language),
                description = AppStrings.tutorialStep2Desc(language),
                icon = Icons.AutoMirrored.Filled.Send,
                accentColor = CyberBlue
            ),
            TutorialStep(
                title = AppStrings.tutorialStep3Title(language),
                description = AppStrings.tutorialStep3Desc(language),
                icon = Icons.Default.VpnKey,
                accentColor = NeonPurple
            ),
            TutorialStep(
                title = AppStrings.tutorialStep4Title(language),
                description = AppStrings.tutorialStep4Desc(language),
                icon = Icons.Default.Speed,
                accentColor = Color(0xFF10B981)
            ),
            TutorialStep(
                title = AppStrings.tutorialStep5Title(language),
                description = AppStrings.tutorialStep5Desc(language),
                icon = Icons.Default.FilterList,
                accentColor = CyberBlue
            ),
            TutorialStep(
                title = AppStrings.tutorialStep6Title(language),
                description = AppStrings.tutorialStep6Desc(language),
                icon = Icons.Default.DeleteSweep,
                accentColor = StatusRed
            ),
            TutorialStep(
                title = AppStrings.tutorialStep7Title(language),
                description = AppStrings.tutorialStep7Desc(language),
                icon = Icons.Default.ContentCopy,
                accentColor = NeonPurple
            ),
            TutorialStep(
                title = AppStrings.tutorialStep8Title(language),
                description = AppStrings.tutorialStep8Desc(language),
                icon = Icons.Default.Settings,
                accentColor = Color(0xFFF59E0B)
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Skip / Close button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStepIndex > 0) {
                        Text(
                            text = AppStrings.tutorialStepCounter(language, currentStepIndex, totalSteps),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Spacer(modifier = Modifier.width(1.dp))
                    }

                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("skip_tutorial_btn")
                    ) {
                        Text(
                            text = AppStrings.tutorialSkip(language),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Main Content
                AnimatedContent(
                    targetState = currentStepIndex,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(top = 70.dp, bottom = 100.dp),
                    label = "tutorial_slide"
                ) { step ->
                    if (step == 0) {
                        // Welcome Screen
                        WelcomeSlide(
                            language = language,
                            onGetStarted = onDismiss,
                            onStartTour = { currentStepIndex = 1 }
                        )
                    } else {
                        // Tutorial Step (1 to 8)
                        val stepData = steps[step - 1]
                        TutorialStepSlide(
                            step = stepData,
                            currentStep = step,
                            totalSteps = totalSteps,
                            language = language
                        )
                    }
                }

                // Bottom Navigation Bar
                if (currentStepIndex > 0) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(24.dp)
                    ) {
                        // Dots Indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (i in 1..totalSteps) {
                                val isSelected = i == currentStepIndex
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp)
                                        .size(if (isSelected) 10.dp else 6.dp)
                                        .background(
                                            color = if (isSelected) CyberBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Back & Next Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { currentStepIndex-- },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tutorial_back_btn"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(AppStrings.tutorialBack(language), fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    if (currentStepIndex < totalSteps) {
                                        currentStepIndex++
                                    } else {
                                        onDismiss()
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("tutorial_next_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color(0xFF040A18)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = if (currentStepIndex < totalSteps) AppStrings.tutorialNext(language) else AppStrings.tutorialFinish(language),
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeSlide(
    language: AppLanguage,
    onGetStarted: () -> Unit,
    onStartTour: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_veil_logo),
            contentDescription = "Veil Connect Logo",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(28.dp))
                .border(2.dp, CyberBlue.copy(alpha = 0.7f), RoundedCornerShape(28.dp)),
            contentScale = ContentScale.Crop
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = AppStrings.welcomeTitle(language),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = AppStrings.tagline(language),
            style = MaterialTheme.typography.titleSmall,
            color = CyberBlue,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = AppStrings.welcomeSubtitle(language),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            lineHeight = 22.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = onStartTour,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("start_guided_tour_btn"),
            colors = ButtonDefaults.buttonColors(containerColor = CyberBlue, contentColor = Color(0xFF040A18)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(AppStrings.startTour(language), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("welcome_get_started_btn"),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(AppStrings.getStarted(language), fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

@Composable
private fun TutorialStepSlide(
    step: TutorialStep,
    currentStep: Int,
    totalSteps: Int,
    language: AppLanguage
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(90.dp)
                .background(step.accentColor.copy(alpha = 0.15f), CircleShape)
                .border(2.dp, step.accentColor.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = step.icon,
                contentDescription = step.title,
                tint = step.accentColor,
                modifier = Modifier.size(46.dp)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = step.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        ) {
            Box(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = step.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    lineHeight = 24.sp,
                    fontSize = 14.sp
                )
            }
        }
    }
}
