package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.ui.theme.AppStrings

private enum class SelectionType {
    PRESET_10,
    PRESET_20,
    PRESET_50,
    CUSTOM
}

@Composable
fun CustomPingTestDialog(
    totalAvailable: Int,
    language: AppLanguage,
    accentColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (count: Int) -> Unit
) {
    var selectionType by remember {
        mutableStateOf(
            when {
                totalAvailable <= 10 -> SelectionType.PRESET_10
                totalAvailable <= 20 -> SelectionType.PRESET_20
                else -> SelectionType.PRESET_20
            }
        )
    }

    var customText by remember { mutableStateOf("15") }
    val customValue = customText.toIntOrNull()
    val isCustomValid = customValue != null && customValue > 0

    val effectiveCount = when (selectionType) {
        SelectionType.PRESET_10 -> 10.coerceAtMost(totalAvailable.coerceAtLeast(1))
        SelectionType.PRESET_20 -> 20.coerceAtMost(totalAvailable.coerceAtLeast(1))
        SelectionType.PRESET_50 -> 50.coerceAtMost(totalAvailable.coerceAtLeast(1))
        SelectionType.CUSTOM -> (customValue ?: 10).coerceAtMost(totalAvailable.coerceAtLeast(1))
    }

    val isConfirmEnabled = if (selectionType == SelectionType.CUSTOM) isCustomValid else true

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("custom_ping_test_dialog"),
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(accentColor.copy(alpha = 0.15f), CircleShape)
                    .border(1.dp, accentColor.copy(alpha = 0.4f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Speed,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Text(
                text = AppStrings.customPingTestTitle(language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = AppStrings.customPingTestDesc(language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Presets row: 10, 20, 50, Custom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        SelectionType.PRESET_10 to "10",
                        SelectionType.PRESET_20 to "20",
                        SelectionType.PRESET_50 to "50",
                        SelectionType.CUSTOM to if (language == AppLanguage.PERSIAN) "دلخواه" else "Custom"
                    ).forEach { (type, label) ->
                        FilterChip(
                            selected = selectionType == type,
                            onClick = { selectionType = type },
                            label = { Text(label, fontSize = 11.sp, fontWeight = if (selectionType == type) FontWeight.Bold else FontWeight.Normal) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = accentColor.copy(alpha = 0.25f),
                                selectedLabelColor = accentColor
                            ),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // If Custom selected, show input field
                if (selectionType == SelectionType.CUSTOM) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 4) {
                                customText = input
                            }
                        },
                        label = { Text(AppStrings.customAmount(language), fontSize = 12.sp) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_test_input"),
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            focusedLabelColor = accentColor
                        ),
                        isError = !isCustomValid && customText.isNotEmpty()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Available helper note
                Text(
                    text = AppStrings.availableToTest(language, totalAvailable),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                )

                if (effectiveCount < totalAvailable) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (language == AppLanguage.PERSIAN)
                            "ابتدا مواردی که تست نشده‌اند در اولویت سنجش قرار می‌گیرند."
                        else
                            "Untested configurations will be prioritized first.",
                        style = MaterialTheme.typography.labelSmall,
                        color = accentColor,
                        fontSize = 10.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(effectiveCount)
                    onDismiss()
                },
                enabled = isConfirmEnabled && totalAvailable > 0,
                modifier = Modifier.testTag("start_custom_test_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = if (accentColor == Color(0xFF00E5FF)) Color(0xFF040A18) else Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "${AppStrings.startTesting(language)} ($effectiveCount)",
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(AppStrings.cancelAction(language))
            }
        }
    )
}
