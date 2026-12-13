package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppLanguage
import com.example.data.model.TestStatus
import com.example.ui.theme.AppStrings
import com.example.ui.theme.StatusAmber
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusMuted
import com.example.ui.theme.StatusOrange
import com.example.ui.theme.StatusRed

@Composable
fun StatusBadge(
    status: TestStatus,
    latencyMs: Long?,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor, label) = when (status) {
        TestStatus.EXCELLENT -> Triple(
            StatusGreen.copy(alpha = 0.15f),
            StatusGreen,
            if (latencyMs != null) "${latencyMs}ms • ${AppStrings.statusExcellent(language)}" else AppStrings.statusExcellent(language)
        )
        TestStatus.GOOD -> Triple(
            StatusAmber.copy(alpha = 0.15f),
            StatusAmber,
            if (latencyMs != null) "${latencyMs}ms • ${AppStrings.statusGood(language)}" else AppStrings.statusGood(language)
        )
        TestStatus.SLOW -> Triple(
            StatusOrange.copy(alpha = 0.15f),
            StatusOrange,
            if (latencyMs != null) "${latencyMs}ms • ${AppStrings.statusSlow(language)}" else AppStrings.statusSlow(language)
        )
        TestStatus.TIMEOUT -> Triple(
            StatusRed.copy(alpha = 0.15f),
            StatusRed,
            AppStrings.statusTimeout(language)
        )
        TestStatus.FAILED, TestStatus.INVALID -> Triple(
            StatusRed.copy(alpha = 0.15f),
            StatusRed,
            AppStrings.statusFailed(language)
        )
        TestStatus.TESTING -> Triple(
            Color(0xFF38BDF8).copy(alpha = 0.18f),
            Color(0xFF38BDF8),
            AppStrings.statusTesting(language)
        )
        TestStatus.NOT_TESTED -> Triple(
            StatusMuted.copy(alpha = 0.15f),
            StatusMuted,
            AppStrings.statusNotTested(language)
        )
    }

    Box(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(8.dp))
            .border(0.8.dp, textColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(textColor, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = textColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
