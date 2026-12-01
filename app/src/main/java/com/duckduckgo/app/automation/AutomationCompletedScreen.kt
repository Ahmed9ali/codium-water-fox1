/*
 * Copyright (c) 2025 DuckDuckGo
 * ... license header ...
 */

package com.duckduckgo.app.automation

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.app.browser.R
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme
import com.duckduckgo.mobile.android.R.drawable

@Composable
fun AutomationCompletedScreen(
    groupName: String,
    mode: String,
    totalFilled: Int,
    onViewLogs: () -> Unit,
    onRunAgain: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DuckDuckGoTheme.colors.backgrounds.background),
    ) {
        AutomationTopBar(
            title = "",
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(20.dp))

            // soft halo + gradient disc
            Box(
                modifier = Modifier
                    .size(132.dp)
                    .clip(CircleShape)
                    .background(AutoUi.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(CircleShape)
                        .background(AutoUi.gradient),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(drawable.ic_check_24),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(48.dp),
                    )
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = stringResource(R.string.automation_completed_title),
                color = DuckDuckGoTheme.colors.text.primary,
                fontFamily = VarelaRound,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = stringResource(R.string.automation_completed_desc),
                color = DuckDuckGoTheme.colors.text.secondary,
                fontFamily = VarelaRound,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(Modifier.height(30.dp))

            val shape = RoundedCornerShape(AutoUi.cardRadius)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(DuckDuckGoTheme.colors.backgrounds.surface, shape)
                    .border(1.dp, AutoUi.hairline(), shape)
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                StatRow(stringResource(R.string.automation_data_set_label), groupName)
                StatRow(stringResource(R.string.automation_mode_label), if (mode == "series") "In Series" else "Random")
                StatRow(stringResource(R.string.automation_total_filled_label), "$totalFilled / $totalFilled")
            }

            Spacer(Modifier.weight(1f))

            DdgPrimaryButton(
                text = stringResource(R.string.automation_view_logs_btn),
                onClick = onViewLogs,
            )

            Spacer(Modifier.height(12.dp))

            DdgSecondaryButton(
                text = stringResource(R.string.automation_run_again),
                onClick = onRunAgain,
            )

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = DuckDuckGoTheme.colors.text.secondary,
            fontFamily = VarelaRound,
            fontSize = 14.sp,
        )
        Text(
            text = value,
            color = DuckDuckGoTheme.colors.text.primary,
            fontFamily = VarelaRound,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}